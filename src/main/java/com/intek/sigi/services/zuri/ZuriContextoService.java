package com.intek.sigi.services.zuri;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Arma el "contexto" que Zuri necesita para hablar de las alertas reales de SIGI.
 *
 * Importante: los cálculos (días que faltan para un plazo, días de incapacidad, prioridad)
 * se hacen aquí en Java. El modelo de IA solo redacta; los modelos pequeños se equivocan
 * con fechas y restas, así que no se le deja esa tarea.
 *
 * Por protección de datos (Ley 1581 de 2012) no se envían diagnósticos ni historias clínicas:
 * la base de datos de SIGI no los guarda y esta consulta tampoco los busca.
 */
@Service
public class ZuriContextoService {

    private static final Logger log = LoggerFactory.getLogger(ZuriContextoService.class);

    /** Máximo de alertas que se le pasan al modelo, para no hacerlo lento. */
    private static final int MAX_ALERTAS = 15;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String CONSULTA_ALERTAS_PENDIENTES = """
            SELECT a.tipo,
                   a.prioridad,
                   a.escalada,
                   c.consecutivo,
                   c.id_caso,
                   c.estado,
                   c.fecha_inicio,
                   c.fecha_fin,
                   c.dias,
                   c.fecha_limite_transcripcion,
                   tn.nombre AS tipo_novedad,
                   col.nombre_completo AS colaborador,
                   (SELECT af.documentos_faltantes FROM aviso_faltantes af
                     WHERE af.id_caso = c.id_caso
                     ORDER BY af.fecha_envio DESC, af.id_aviso DESC LIMIT 1) AS documentos_faltantes,
                   (SELECT af.fecha_limite FROM aviso_faltantes af
                     WHERE af.id_caso = c.id_caso
                     ORDER BY af.fecha_envio DESC, af.id_aviso DESC LIMIT 1) AS limite_documentos
            FROM alerta a
            LEFT JOIN caso c ON c.id_caso = a.id_caso
            LEFT JOIN tipo_novedad tn ON tn.codigo = c.codigo_tipo_novedad
            LEFT JOIN colaborador col ON col.id_colaborador = c.id_colaborador
            WHERE a.atendida = FALSE
            ORDER BY a.prioridad ASC, a.generada_el ASC
            LIMIT ?
            """;

    private final JdbcTemplate jdbcTemplate;

    public ZuriContextoService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Devuelve las alertas pendientes: como lista (para el resumen) y como texto (para el modelo).
     * Si la base de datos falla, devuelve un contexto "no disponible" en vez de romper el chat.
     */
    public ContextoAlertas obtenerAlertasPendientes() {
        LocalDate hoy = LocalDate.now();
        List<Map<String, Object>> filas;
        try {
            filas = jdbcTemplate.queryForList(CONSULTA_ALERTAS_PENDIENTES, MAX_ALERTAS);
        } catch (DataAccessException e) {
            log.warn("Zuri: no se pudieron consultar las alertas: {}", e.getMessage());
            return new ContextoAlertas(false, "", List.of());
        }

        if (filas.isEmpty()) {
            return new ContextoAlertas(true, "No hay alertas pendientes.", List.of());
        }

        List<AlertaPendiente> alertas = new ArrayList<>();
        StringBuilder texto = new StringBuilder();
        for (Map<String, Object> fila : filas) {
            AlertaPendiente alerta = construirAlerta(fila, hoy);
            alertas.add(alerta);
            texto.append(alerta.lineaParaModelo()).append('\n');
        }
        return new ContextoAlertas(true, texto.toString().strip(), List.copyOf(alertas));
    }

    /** Convierte una fila de la consulta en una alerta con su situación y acción sugerida. */
    private AlertaPendiente construirAlerta(Map<String, Object> fila, LocalDate hoy) {
        Object consecutivoBd = fila.get("consecutivo");
        Object idCaso = fila.get("id_caso");
        String caso = consecutivoBd != null ? consecutivoBd.toString()
                : (idCaso != null ? "#" + idCaso : "Sin caso asociado");
        String tipo = texto(fila.get("tipo"));
        int prioridad = fila.get("prioridad") instanceof Number n ? n.intValue() : 9;
        String novedad = fila.get("tipo_novedad") != null ? fila.get("tipo_novedad").toString() : "Novedad";
        boolean escalada = Boolean.TRUE.equals(fila.get("escalada"));

        // Día actual de incapacidad (solo casos vigentes: ya iniciados y sin terminar).
        LocalDate fechaInicio = fecha(fila.get("fecha_inicio"));
        LocalDate fechaFin = fecha(fila.get("fecha_fin"));
        Long diaActual = null;
        if (fechaInicio != null && fechaFin != null && !fechaInicio.isAfter(hoy) && !fechaFin.isBefore(hoy)) {
            diaActual = ChronoUnit.DAYS.between(fechaInicio, hoy) + 1;
        }

        LocalDate limiteTranscripcion = fecha(fila.get("fecha_limite_transcripcion"));
        String plazoTranscripcion = limiteTranscripcion != null ? describirPlazo(limiteTranscripcion, hoy) : null;
        Object faltantes = fila.get("documentos_faltantes");
        LocalDate limiteDocumentos = fecha(fila.get("limite_documentos"));
        String plazoDocumentos = limiteDocumentos != null ? describirPlazo(limiteDocumentos, hoy) : null;

        String situacion = describirSituacion(tipo, novedad, diaActual, plazoTranscripcion, faltantes, plazoDocumentos);
        if (escalada) {
            situacion += " (escalada)";
        }
        String accion = accionSugerida(tipo, diaActual);

        // Línea completa para el modelo de IA.
        StringBuilder linea = new StringBuilder("- Caso ").append(caso);
        linea.append(" | Prioridad: ").append(nombrePrioridad(prioridad));
        linea.append(" | Alerta: ").append(nombreTipoAlerta(tipo));
        agregar(linea, "Colaborador", fila.get("colaborador"));
        agregar(linea, "Novedad", novedad);
        agregar(linea, "Estado del caso", fila.get("estado"));
        if (diaActual != null) {
            linea.append(" | Vigente: hoy va en el día ").append(diaActual).append(" de incapacidad");
        } else if (fila.get("dias") != null) {
            linea.append(" | Duración: ").append(fila.get("dias")).append(" días");
        }
        if (plazoTranscripcion != null) {
            linea.append(" | Plazo de transcripción: ").append(plazoTranscripcion);
        }
        if (faltantes != null) {
            linea.append(" | Documentos faltantes: ").append(faltantes);
            if (plazoDocumentos != null) {
                linea.append(" (entrega: ").append(plazoDocumentos).append(')');
            }
        }
        if (escalada) {
            linea.append(" | Escalada: sí");
        }
        linea.append(" | Acción sugerida: ").append(accion);

        return new AlertaPendiente(caso, prioridad, nombreTipoAlerta(tipo), situacion, accion, linea.toString());
    }

    /** Frase corta que explica qué pasa con el caso, según el tipo de alerta. */
    private static String describirSituacion(String tipo, String novedad, Long diaActual, String plazoTranscripcion,
                                             Object faltantes, String plazoDocumentos) {
        String t = tipo == null ? "" : tipo;
        return switch (t) {
            case "DOCUMENTO_FALTANTE" -> "Falta: " + (faltantes != null ? faltantes : "documentación del caso")
                    + (plazoDocumentos != null ? ". La entrega " + plazoDocumentos : "");
            case "PLAZO_TRANSCRIPCION" -> novedad + ". La transcripción "
                    + (plazoTranscripcion != null ? plazoTranscripcion : "tiene el plazo próximo");
            case "INCAPACIDAD_PROLONGADA" -> novedad
                    + (diaActual != null ? ". Hoy va en el día " + diaActual + " de incapacidad" : ". Incapacidad prolongada");
            case "RECHAZO" -> novedad + ". La entidad rechazó el caso";
            case "PAGO_PENDIENTE" -> novedad + ". Cobrado y la entidad aún no paga";
            default -> novedad + (plazoTranscripcion != null ? ". La transcripción " + plazoTranscripcion : "");
        };
    }

    /**
     * Acción que indica el procedimiento para cada tipo de alerta.
     * Se define aquí (y no la decide la IA) para que siempre sea la regla correcta.
     */
    static String accionSugerida(String tipo, Long diaActual) {
        String t = tipo == null ? "" : tipo;
        return switch (t) {
            case "DOCUMENTO_FALTANTE" -> "Contactar al colaborador para que entregue los documentos dentro de "
                    + "los 3 días hábiles. Si no los entrega, hacer el segundo llamado avisando que será citado "
                    + "con la coordinación de Administración de Personal.";
            case "PLAZO_TRANSCRIPCION" -> "Transcribir (radicar) el caso ante la entidad antes de la fecha límite "
                    + "y dejar la evidencia de la gestión.";
            case "INCAPACIDAD_PROLONGADA" -> accionProlongada(diaActual);
            case "RECHAZO" -> "Revisar la causal de rechazo, subsanar y solicitar de nuevo la transcripción en el "
                    + "portal de la entidad. Si la causal es improcedente, pasar el caso al área jurídica "
                    + "(derecho de petición).";
            case "PAGO_PENDIENTE" -> "Hacer seguimiento del cobro en el portal de la entidad. Si incumple el pago, "
                    + "buscar un acuerdo con la entidad o iniciar el cobro persuasivo.";
            default -> "Revisar el caso en SIGI y validar el siguiente paso con la coordinación.";
        };
    }

    private static String accionProlongada(Long diaActual) {
        if (diaActual == null || diaActual < 120) {
            return "Solicitar a la EPS el concepto de rehabilitación antes del día 120 y enviarlo al fondo "
                    + "de pensiones (AFP) antes del día 150.";
        }
        if (diaActual < 150) {
            return "Enviar el concepto de rehabilitación a la AFP antes del día 150. Si la EPS no lo expidió, "
                    + "notificar a la EPS, la ARL, la AFP y al trabajador.";
        }
        if (diaActual <= 180) {
            return "Confirmar que el concepto de rehabilitación se envió a la AFP y preparar el aviso al "
                    + "colaborador: después del día 180 se suspende el pago por nómina.";
        }
        return "Informar al colaborador la suspensión del pago por nómina: desde el día 181 debe tramitar "
                + "el reconocimiento ante el fondo de pensiones o la EPS.";
    }

    /** "vence hoy", "vence en 2 días (30/11/2026)", "vencido hace 3 días (25/11/2026)". */
    static String describirPlazo(LocalDate limite, LocalDate hoy) {
        long dias = ChronoUnit.DAYS.between(hoy, limite);
        String fecha = limite.format(FORMATO_FECHA);
        if (dias == 0) {
            return "vence HOY (" + fecha + ")";
        } else if (dias == 1) {
            return "vence MAÑANA (" + fecha + ")";
        } else if (dias > 1) {
            return "vence en " + dias + " días (" + fecha + ")";
        } else if (dias == -1) {
            return "VENCIDO hace 1 día (" + fecha + ")";
        }
        return "VENCIDO hace " + (-dias) + " días (" + fecha + ")";
    }

    static String nombrePrioridad(int prioridad) {
        return switch (prioridad) {
            case 1 -> "ALTA";
            case 2 -> "MEDIA";
            case 3 -> "BAJA";
            default -> "SIN DEFINIR";
        };
    }

    static String nombreTipoAlerta(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return "Sin tipo";
        }
        return switch (tipo) {
            case "DOCUMENTO_FALTANTE" -> "Documento faltante";
            case "PLAZO_TRANSCRIPCION" -> "Plazo de transcripción próximo";
            case "INCAPACIDAD_PROLONGADA" -> "Incapacidad prolongada";
            case "RECHAZO" -> "Rechazo de la entidad";
            case "PAGO_PENDIENTE" -> "Pago pendiente de la entidad";
            default -> tipo.replace('_', ' ').toLowerCase();
        };
    }

    private static void agregar(StringBuilder linea, String etiqueta, Object valor) {
        if (valor != null && !valor.toString().isBlank()) {
            linea.append(" | ").append(etiqueta).append(": ").append(valor);
        }
    }

    private static String texto(Object valor) {
        return valor == null ? null : valor.toString();
    }

    private static LocalDate fecha(Object valor) {
        if (valor instanceof Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        if (valor instanceof LocalDate localDate) {
            return localDate;
        }
        return null;
    }

    /**
     * @param disponible  false si la base de datos no respondió
     * @param texto       una línea por alerta, lista para el modelo
     * @param alertas     alertas pendientes, ordenadas de la más a la menos urgente
     */
    public record ContextoAlertas(boolean disponible, String texto, List<AlertaPendiente> alertas) {

        public int total() {
            return alertas.size();
        }

        public long totalAltas() {
            return alertas.stream().filter(a -> a.prioridad() == 1).count();
        }

        /** Busca una alerta pendiente por consecutivo del caso (sin importar mayúsculas). */
        public List<AlertaPendiente> delCaso(String consecutivo) {
            return alertas.stream().filter(a -> a.caso().equalsIgnoreCase(consecutivo)).toList();
        }
    }

    /**
     * Una alerta pendiente ya interpretada.
     *
     * @param caso             consecutivo del caso
     * @param prioridad        1 alta, 2 media, 3 baja
     * @param tipo             tipo de alerta legible
     * @param situacion        qué pasa, en una frase
     * @param accion           acción sugerida según el procedimiento
     * @param lineaParaModelo  descripción completa que se le pasa a la IA
     */
    public record AlertaPendiente(String caso, int prioridad, String tipo, String situacion, String accion,
                                  String lineaParaModelo) {
    }
}
