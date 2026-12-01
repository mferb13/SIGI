
package com.intek.sigi.controllers.conciliacion;

import com.intek.sigi.entities.Conciliacion;
import com.intek.sigi.services.conciliacion.ConciliacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conciliaciones")
public class ConciliacionController {

    private final ConciliacionService service;

    public ConciliacionController(ConciliacionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Conciliacion> registrar(
            @RequestBody Conciliacion conciliacion) {
        return ResponseEntity.ok(service.registrar(conciliacion));
    }

    @GetMapping
    public ResponseEntity<List<Conciliacion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Conciliacion> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Conciliacion> actualizar(
            @PathVariable Long id,
            @RequestBody Conciliacion datos) {
        return ResponseEntity.ok(service.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
