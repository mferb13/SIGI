
package com.intek.sigi.controllers.seguimiento;

import com.intek.sigi.entities.HitoProlongacion;
import com.intek.sigi.services.seguimiento.HitoProlongacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seguimiento")
@CrossOrigin(origins = "*")
public class HitoProlongacionController {

    private final HitoProlongacionService service;

    public HitoProlongacionController(HitoProlongacionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<HitoProlongacion> registrar(
            @RequestBody HitoProlongacion hito) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.registrar(hito));
    }

    @GetMapping
    public ResponseEntity<List<HitoProlongacion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HitoProlongacion> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HitoProlongacion> actualizar(
            @PathVariable Long id,
            @RequestBody HitoProlongacion hito) {
        return ResponseEntity.ok(service.actualizar(id, hito));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
