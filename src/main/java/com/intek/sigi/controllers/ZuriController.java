package com.intek.sigi.controllers;

import com.intek.sigi.services.zuri.ZuriService;
import com.intek.sigi.services.zuri.ZuriService.MensajeChat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/**
 * API del asistente Zuri. La usa el panel de chat de la pantalla de alertas.
 *
 * POST /api/zuri/chat
 * Cuerpo:    { "mensajes": [ { "rol": "usuario", "contenido": "..." }, ... ] }
 * Respuesta: { "respuesta": "..." }
 */
@RestController
@RequestMapping("/api/zuri")
public class ZuriController {

    private final ZuriService zuriService;

    public ZuriController(ZuriService zuriService) {
        this.zuriService = zuriService;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody PeticionChat peticion) {
        if (peticion == null || peticion.mensajes() == null || peticion.mensajes().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Escribe una pregunta para Zuri."));
        }

        try {
            String respuesta = zuriService.responder(peticion.mensajes());
            return ResponseEntity.ok(Map.of("respuesta", respuesta));
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error",
                            "Zuri no está disponible. Verifica que Ollama esté abierto y que el modelo esté descargado."));
        }
    }

    /** Conversación completa enviada desde la pantalla. */
    public record PeticionChat(List<MensajeChat> mensajes) {
    }
}
