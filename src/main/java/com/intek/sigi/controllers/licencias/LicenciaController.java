
package com.intek.sigi.controllers.licencias;

import com.intek.sigi.entities.Licencia;
import com.intek.sigi.services.licencias.LicenciaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/licencias")
@CrossOrigin(origins = "*")
public class LicenciaController {

    private final LicenciaService service;

    public LicenciaController(LicenciaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Licencia> registrar(
            @RequestBody Licencia licencia) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.registrar(licencia));
    }

    @GetMapping
    public ResponseEntity<List<Licencia>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Licencia> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Licencia> actualizar(
            @PathVariable Long id,
            @RequestBody Licencia licencia) {
        return ResponseEntity.ok(service.actualizar(id, licencia));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
