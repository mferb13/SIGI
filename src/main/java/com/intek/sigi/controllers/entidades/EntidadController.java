
package com.intek.sigi.controllers.entidades;

import com.intek.sigi.entities.Entidad;
import com.intek.sigi.services.entidades.EntidadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entidades")
@CrossOrigin(origins = "*")
public class EntidadController {

    private final EntidadService service;

    public EntidadController(EntidadService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Entidad> registrar(
            @RequestBody Entidad entidad) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.registrar(entidad));
    }

    @GetMapping
    public ResponseEntity<List<Entidad>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Entidad> buscar(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Entidad> actualizar(
            @PathVariable Integer id,
            @RequestBody Entidad entidad) {
        return ResponseEntity.ok(service.actualizar(id, entidad));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
