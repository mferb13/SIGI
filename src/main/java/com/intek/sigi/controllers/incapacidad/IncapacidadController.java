
package com.intek.sigi.controllers.incapacidad;

import com.intek.sigi.entities.Incapacidad;
import com.intek.sigi.services.incapacidad.IncapacidadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incapacidades")
@CrossOrigin(origins = "*")
public class IncapacidadController {

    private final IncapacidadService service;

    public IncapacidadController(IncapacidadService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Incapacidad> registrar(
            @RequestBody Incapacidad incapacidad) {
        return ResponseEntity.status(201)
                .body(service.registrar(incapacidad));
    }

    @GetMapping
    public ResponseEntity<List<Incapacidad>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Incapacidad> buscar(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Incapacidad> actualizar(
            @PathVariable Long id,
            @RequestBody Incapacidad incapacidad) {
        return ResponseEntity.ok(
                service.actualizar(id, incapacidad));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
