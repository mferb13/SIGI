package com.intek.sigi.controllers.transcripciones;

import com.intek.sigi.entities.Transcripcion;
import com.intek.sigi.services.transcripciones.TranscripcionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transcripciones")
public class TranscripcionController {

    private final TranscripcionService service;

    public TranscripcionController(TranscripcionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Transcripcion> registrar(@RequestBody Transcripcion datos) {
        return ResponseEntity.ok(service.registrar(datos));
    }

    @GetMapping
    public ResponseEntity<List<Transcripcion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transcripcion> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Transcripcion> actualizar(
            @PathVariable Long id, @RequestBody Transcripcion datos) {
        return ResponseEntity.ok(service.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}