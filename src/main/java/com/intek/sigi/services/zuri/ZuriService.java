package com.intek.sigi.services.zuri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Servicio del asistente Zuri.
 *
 * Envía la conversación del usuario a un modelo de lenguaje que corre localmente
 * en Ollama (http://localhost:11434). Los datos no salen del equipo, lo que ayuda
 * a cumplir la Ley 1581 de 2012 sobre datos sensibles de salud.
 *
 * Versión A: Zuri responde dudas sobre el procedimiento de incapacidades y licencias.
 * Versión B (pendiente): agregar al contexto las alertas reales de la base de datos.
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

    private final RestClient restClient;
    private final String modelo;

    public ZuriService(@Value("${zuri.ollama.url}") String urlOllama,
                       @Value("${zuri.ollama.modelo}") String modelo,
                       @Value("${zuri.ollama.timeout-segundos:120}") int timeoutSegundos) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(5));
        fabrica.setReadTimeout(Duration.ofSeconds(timeoutSegundos));

        this.restClient = RestClient.builder()
                .baseUrl(urlOllama)
                .requestFactory(fabrica)
                .build();
        this.modelo = modelo;
    }

    /**
     * Recibe la conversación (del más antiguo al más reciente) y devuelve la respuesta de Zuri.
     *
     * @throws org.springframework.web.client.RestClientException si Ollama no está disponible.
     */
    public String responder(List<MensajeChat> historial) {
        List<Map<String, String>> mensajes = new ArrayList<>();
        mensajes.add(Map.of("role", "system", "content", INSTRUCCIONES));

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

        Map<String, Object> cuerpo = Map.of(
                "model", modelo,
                "stream", false,
                "messages", mensajes,
                "options", Map.of("temperature", 0.1)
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
        return respuesta.message().content().strip();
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
