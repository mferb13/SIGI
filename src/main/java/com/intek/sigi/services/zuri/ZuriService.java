package com.intek.sigi.services.zuri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Servicio del asistente Zuri.
 *
 * Envía la conversación del usuario a un modelo de lenguaje que corre localmente
 * en Ollama (http://localhost:11434). Los datos no salen del equipo, lo que ayuda
 * a cumplir la Ley 1581 de 2012 sobre datos sensibles de salud.
 *
 * Versión A: Zuri responde dudas sobre el procedimiento de incapacidades y licencias.
 * Versión B: además resume y responde sobre las alertas pendientes reales de la base de datos
 * (ver {@link ZuriContextoService}).
 */
@Service
public class ZuriService {

    /** Máximo de mensajes previos que se envían al modelo (para no hacerlo lento). */
    private static final int MAX_MENSAJES_HISTORIAL = 10;

    /** Máximo de caracteres por mensaje del usuario. */
    private static final int MAX_CARACTERES_MENSAJE = 1500;

    /** Instrucciones fijas: quién es Zuri y qué reglas del procedimiento conoce. */
    private static final String INSTRUCCIONES = """
            Eres Zuri, el asistente del sistema SIGI de INTEK S.A. Ayudas al personal de \
            Administración de Personal (Gestión Humana) con el trámite de incapacidades médicas \
            y licencias de maternidad y paternidad.

            Reglas de comportamiento:
            - Responde siempre en español, de forma breve y clara (máximo 6 líneas o una lista corta).
            - Usa SOLO la información del procedimiento que aparece abajo. Si la pregunta no se \
            puede responder con ella, dilo y sugiere consultar a la coordinación de Administración de Personal.
            - No inventes plazos, porcentajes, normas ni nombres de entidades.
            - Las ÚNICAS entidades con información propia en el procedimiento son: Salud Total, \
            Nueva EPS, SOS, Sanitas, SURA EPS, Asmet Salud, ARL SURA y Famisanar. No relaciones \
            unas entidades con otras ni digas que una pertenece a otra.
            - Si te preguntan por una entidad que NO está en esa lista, empieza diciendo: \
            "El procedimiento no tiene información específica de esa entidad." Luego puedes explicar \
            las reglas generales (porcentajes de pago, documentos) aclarando que aplican a todas las EPS, \
            y sugiere confirmar los plazos con la coordinación de Administración de Personal.
            - No des diagnósticos médicos ni pidas o analices historias clínicas.
            - Tus respuestas son de apoyo: un auxiliar debe validarlas antes de tomar decisiones.

            PROCEDIMIENTO DE INCAPACIDADES Y LICENCIAS (resumen):

            Recepción:
            - El colaborador informa de inmediato al jefe inmediato y a Administración de Personal, \
            para gestionar su reemplazo.
            - Canales: recepción, oficinas principales (auxiliares administrativas), líderes comerciales \
            y correo electrónico. Siempre debe llegar la documentación física a Administración de Personal.
            - La incapacidad debe enviarse a más tardar dentro de los 2 días siguientes a la fecha en que fue conferida.

            Documentos por tipo de novedad:
            - Enfermedad general: certificado de incapacidad y epicrisis o documento que soporte la incapacidad.
            - Accidente de tránsito: certificado de incapacidad, epicrisis o soporte, y FURIPS.
            - Accidente laboral: certificado de incapacidad y epicrisis o soporte.
            - Licencia de maternidad: certificado de incapacidad, epicrisis o documento con las semanas \
            de gestación al momento del parto, certificado de nacido vivo, registro civil y fotocopia del documento de identidad.
            - Licencia de paternidad: epicrisis o documento con las semanas de gestación, certificado de \
            nacido vivo, registro civil y fotocopia del documento de identidad de la madre.
            - La epicrisis solo es obligatoria en incapacidades de más de 2 días, accidentes de tránsito \
            o de trabajo y licencias de maternidad y paternidad.
            - Si falta documentación, se notifica al colaborador, que tiene 3 días hábiles para entregarla. \
            Si no la entrega, se hace un segundo llamado avisando que será citado con la coordinación.

            Licencias:
            - Maternidad: 18 semanas (20 si el parto es múltiple). Paternidad: 14 días calendario.
            - La licencia de paternidad debe transcribirse dentro de los 30 días calendario siguientes al nacimiento (todas las EPS).

            Plazos de transcripción por entidad:
            - Salud Total: 12 meses (accidentes de tránsito: 15 días). Nueva EPS: 12 meses. SOS: 12 meses.
            - Sanitas: 3 años. SURA EPS: 150 días calendario. Asmet Salud: 12 meses. ARL SURA: 12 meses.
            - En SOS, Sanitas y Famisanar la transcripción se hace por correo electrónico o de forma presencial.

            Estados de un caso:
            - Transcrita: radicada en la entidad y en verificación.
            - Cobrada: verificada y aprobada por la entidad, pendiente de pago.
            - Rechazada: no fue admitida; se revisa la causal, se subsana y se vuelve a transcribir.
            - Pagada: la entidad hizo el pago.
            - Las entidades tienen máximo 3 años para pagar.

            Porcentajes de pago (sobre el Ingreso Base de Cotización, IBC):
            - Días 1 y 2: 100 %, los asume la empresa.
            - Días 3 a 90: 67 %, los asume la EPS.
            - Días 91 a 180: 50 %, los asume la EPS.
            - Desde el día 181: el colaborador tramita el reconocimiento ante el fondo de pensiones o la EPS.

            Incapacidades prolongadas:
            - Reporte mensual de incapacidades que superen 90, 120, 150 y 180 días.
            - El concepto de rehabilitación de la EPS debe solicitarse antes del día 120 \
            y enviarse al fondo de pensiones (AFP) antes del día 150.
            - Si no se expide, se notifica a la EPS, la ARL, la AFP y al trabajador.
            - Pasados 180 días se informa al colaborador la suspensión del pago por nómina.

            Cobro:
            - Seguimiento semanal en los portales de las EPS y ARL.
            - Rechazos improcedentes o incumplimientos de pago: derecho de petición y, como última opción, acción de tutela (área jurídica).
            - Si pasados 180 días no hay pago, el caso pasa a cartera y luego a jurídica.
            - Reporte de ausentismo al SG-SST los primeros 3 días de cada mes.
            """;

    /**
     * Preguntas y respuestas de ejemplo que se envían antes de la conversación real.
     * Le muestran al modelo el tono, la longitud y qué hacer cuando no tiene la información.
     */
    private static final String[][] EJEMPLOS = {
            {
                    "¿Cuánto tiempo hay para transcribir una incapacidad en Nueva EPS?",
                    "Según el procedimiento, en Nueva EPS el plazo de transcripción es de 12 meses."
            },
            {
                    "¿Cuál es el plazo de transcripción en Compensar?",
                    "El procedimiento no tiene información específica de esa entidad. "
                            + "Te sugiero confirmar el plazo con la coordinación de Administración de Personal. "
                            + "Como referencia general, los porcentajes de pago son los mismos para todas las EPS: "
                            + "67 % del IBC del día 3 al 90 y 50 % del día 91 al 180."
            },
            {
                    "¿Qué enfermedad tiene el colaborador según su epicrisis?",
                    "No puedo dar diagnósticos ni analizar historias clínicas o epicrisis. "
                            + "Ese documento solo se usa como soporte del trámite y su contenido es reservado."
            }
    };

    /** Máximo de alertas que se muestran en el resumen. */
    private static final int MAX_ALERTAS_RESUMEN = 5;

    /** Detecta consecutivos de caso escritos por el usuario, por ejemplo DEMO-005 o INC-2026-001. */
    private static final Pattern PATRON_CASO = Pattern.compile("\\b[A-Za-z]{1,6}(?:-\\d{1,6}){1,3}\\b");

    private static final DateTimeFormatter FORMATO_HOY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RestClient restClient;
    private final String modelo;
    private final ZuriContextoService contextoService;

    public ZuriService(@Value("${zuri.ollama.url}") String urlOllama,
                       @Value("${zuri.ollama.modelo}") String modelo,
                       @Value("${zuri.ollama.timeout-segundos:120}") int timeoutSegundos,
                       ZuriContextoService contextoService) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(5));
        fabrica.setReadTimeout(Duration.ofSeconds(timeoutSegundos));

        this.restClient = RestClient.builder()
                .baseUrl(urlOllama)
                .requestFactory(fabrica)
                .build();
        this.modelo = modelo;
        this.contextoService = contextoService;
    }

    /**
     * Recibe la conversación (del más antiguo al más reciente) y devuelve la respuesta de Zuri.
     * Además de las reglas del procedimiento, le pasa al modelo las alertas pendientes reales.
     *
     * @throws org.springframework.web.client.RestClientException si Ollama no está disponible.
     */
    public String responder(List<MensajeChat> historial) {
        List<Map<String, String>> mensajes = new ArrayList<>();
        mensajes.add(Map.of("role", "system", "content", INSTRUCCIONES));
        // Ejemplos de cómo responder: a un modelo pequeño le ayudan más que las reglas escritas.
        for (String[] ejemplo : EJEMPLOS) {
            mensajes.add(Map.of("role", "user", "content", ejemplo[0]));
            mensajes.add(Map.of("role", "assistant", "content", ejemplo[1]));
        }
        // Alertas reales de la base de datos, justo antes de la conversación.
        ZuriContextoService.ContextoAlertas contexto = contextoService.obtenerAlertasPendientes();
        mensajes.add(Map.of("role", "system", "content", textoAlertas(contexto)));

        int desde = Math.max(0, historial.size() - MAX_MENSAJES_HISTORIAL);
        for (MensajeChat mensaje : historial.subList(desde, historial.size())) {
            if (mensaje == null || mensaje.contenido() == null || mensaje.contenido().isBlank()) {
                continue;
            }
            // Solo se aceptan los roles "usuario" y "zuri"; cualquier otro se trata como usuario.
            String rol = "zuri".equals(mensaje.rol()) ? "assistant" : "user";
            String contenido = mensaje.contenido().strip();
            if (contenido.length() > MAX_CARACTERES_MENSAJE) {
                contenido = contenido.substring(0, MAX_CARACTERES_MENSAJE);
            }
            mensajes.add(Map.of("role", rol, "content", contenido));
        }

        // Si la última pregunta menciona casos, Java verifica cuáles tienen alertas y se lo dice al modelo.
        // (En las pruebas, el modelo confundía un caso inexistente con una entidad.)
        String notaCasos = notaSobreCasosMencionados(ultimaPreguntaDelUsuario(historial), contexto);
        if (notaCasos != null) {
            mensajes.add(Map.of("role", "system", "content", notaCasos));
        }

        return llamarModelo(mensajes);
    }

    private static String ultimaPreguntaDelUsuario(List<MensajeChat> historial) {
        for (int i = historial.size() - 1; i >= 0; i--) {
            MensajeChat mensaje = historial.get(i);
            if (mensaje != null && !"zuri".equals(mensaje.rol()) && mensaje.contenido() != null) {
                return mensaje.contenido();
            }
        }
        return "";
    }

    /** Arma una nota con los datos exactos de cada caso que el usuario menciona. */
    static String notaSobreCasosMencionados(String pregunta, ZuriContextoService.ContextoAlertas contexto) {
        if (!contexto.disponible() || pregunta == null) {
            return null;
        }
        Set<String> casos = new LinkedHashSet<>();
        Matcher matcher = PATRON_CASO.matcher(pregunta);
        while (matcher.find()) {
            casos.add(matcher.group().toUpperCase());
        }
        if (casos.isEmpty()) {
            return null;
        }

        StringBuilder nota = new StringBuilder("DATOS VERIFICADOS DE LOS CASOS QUE MENCIONA EL USUARIO ")
                .append("(son casos de SIGI, no entidades):\n");
        for (String caso : casos) {
            List<ZuriContextoService.AlertaPendiente> alertas = contexto.delCaso(caso);
            if (alertas.isEmpty()) {
                nota.append("- ").append(caso)
                        .append(": NO tiene alertas pendientes en SIGI. Responde exactamente eso y sugiere ")
                        .append("verificar el número del caso.\n");
            } else {
                for (ZuriContextoService.AlertaPendiente alerta : alertas) {
                    nota.append("- ").append(caso).append(": ").append(alerta.tipo()).append(". ")
                            .append(alerta.situacion()).append(". Acción (cópiala tal cual): ")
                            .append(alerta.accion()).append('\n');
                }
            }
        }
        return nota.toString().strip();
    }

    /**
     * Arma el resumen de riesgos prioritarios que Zuri muestra al abrir la pantalla de alertas.
     *
     * Lo construye Java con reglas fijas (orden, plazos y acción de cada alerta), sin llamar a la IA:
     * en las pruebas, el modelo pequeño desordenaba la lista y mezclaba reglas. Así el resumen
     * siempre es correcto, sale al instante y funciona aunque Ollama esté apagado.
     */
    public ResumenAlertas resumirAlertas() {
        ZuriContextoService.ContextoAlertas contexto = contextoService.obtenerAlertasPendientes();

        if (!contexto.disponible()) {
            return new ResumenAlertas(
                    "No pude consultar las alertas en este momento. Puedes hacerme preguntas sobre el procedimiento.",
                    0, "");
        }
        if (contexto.total() == 0) {
            return new ResumenAlertas("No hay alertas pendientes. ¡Todo está al día!", 0, "");
        }

        List<ZuriContextoService.AlertaPendiente> alertas = contexto.alertas();
        StringBuilder texto = new StringBuilder();
        texto.append("Tienes ").append(contexto.total())
                .append(contexto.total() == 1 ? " alerta pendiente" : " alertas pendientes");
        if (contexto.totalAltas() > 0) {
            texto.append(" (").append(contexto.totalAltas()).append(" de prioridad alta)");
        }
        texto.append(". Las más urgentes:\n");

        int mostrar = Math.min(MAX_ALERTAS_RESUMEN, alertas.size());
        for (int i = 0; i < mostrar; i++) {
            ZuriContextoService.AlertaPendiente alerta = alertas.get(i);
            texto.append("\n").append(icono(alerta.prioridad())).append(' ')
                    .append(alerta.caso()).append(" · ").append(alerta.tipo()).append('\n')
                    .append(alerta.situacion()).append(".\n")
                    .append("→ ").append(alerta.accion()).append('\n');
        }
        if (alertas.size() > mostrar) {
            int restantes = alertas.size() - mostrar;
            texto.append("\n…y ").append(restantes)
                    .append(restantes == 1 ? " alerta más en la tabla.\n" : " alertas más en la tabla.\n");
        }

        String primero = alertas.get(0).caso();
        texto.append("\nAtiende primero: ").append(primero).append('.');
        return new ResumenAlertas(texto.toString(), contexto.total(), primero);
    }

    private static String icono(int prioridad) {
        return switch (prioridad) {
            case 1 -> "🔴";
            case 2 -> "🟠";
            default -> "🟢";
        };
    }

    /** Arma el bloque de texto con las alertas que se le entrega al modelo. */
    private String textoAlertas(ZuriContextoService.ContextoAlertas contexto) {
        String hoy = LocalDate.now().format(FORMATO_HOY);
        if (!contexto.disponible()) {
            return "ALERTAS DE SIGI: no se pudieron consultar en este momento. "
                    + "Si te preguntan por casos o alertas, dilo y sugiere revisar la pantalla de alertas.";
        }
        return """
                ALERTAS PENDIENTES EN SIGI (fecha de hoy: %s; %d alertas sin atender):
                %s

                Cómo usar esta lista:
                - Si te preguntan por casos, alertas o qué atender primero, responde SOLO con esta lista.
                - No inventes casos, colaboradores, fechas ni plazos. Copia los plazos tal como aparecen.
                - Para recomendar qué hacer con un caso, usa la "Acción sugerida" de esa línea, sin cambiarla.
                - Si te preguntan por un caso que no está en la lista, di que no tiene alertas pendientes \
                o que no lo encuentras."""
                .formatted(hoy, contexto.total(), contexto.texto());
    }

    /** Envía los mensajes a Ollama y devuelve el texto de la respuesta. */
    private String llamarModelo(List<Map<String, String>> mensajes) {
        Map<String, Object> cuerpo = Map.of(
                "model", modelo,
                "stream", false,
                "messages", mensajes,
                // Mantiene el modelo cargado 30 minutos para que las siguientes respuestas sean más rápidas.
                "keep_alive", "30m",
                // num_ctx: tamaño de la "memoria de trabajo" del modelo. Con el valor por defecto
                // las instrucciones largas pueden quedar recortadas y el modelo empieza a inventar.
                "options", Map.of("temperature", 0.1, "num_ctx", 8192)
        );

        RespuestaOllama respuesta = restClient.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo)
                .retrieve()
                .body(RespuestaOllama.class);

        if (respuesta == null || respuesta.message() == null || respuesta.message().content() == null) {
            return "No pude generar una respuesta. Intenta de nuevo.";
        }
        // La pantalla muestra texto plano: se quitan las marcas de negrita de Markdown.
        return respuesta.message().content().replace("**", "").strip();
    }

    /**
     * Resumen que se muestra al abrir la pantalla.
     *
     * @param texto           lo que dice Zuri
     * @param totalAlertas    alertas pendientes consideradas
     * @param casoMasUrgente  consecutivo del caso con mayor prioridad
     */
    public record ResumenAlertas(String texto, int totalAlertas, String casoMasUrgente) {
    }

    /** Un mensaje de la conversación tal como lo envía la pantalla. rol: "usuario" o "zuri". */
    public record MensajeChat(String rol, String contenido) {
    }

    /** Parte de la respuesta de Ollama que nos interesa. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RespuestaOllama(MensajeOllama message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MensajeOllama(String role, String content) {
    }
}
