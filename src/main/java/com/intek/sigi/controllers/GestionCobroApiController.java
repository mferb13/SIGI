
package com.intek.sigi.controllers;

import com.intek.sigi.entities.GestionCobro;
import com.intek.sigi.services.gestioncobros.GestionCobroService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gestion-cobros")
public class GestionCobroApiController {

    private final GestionCobroService gestionCobroService;

    public GestionCobroApiController(
            GestionCobroService gestionCobroService) {
        this.gestionCobroService = gestionCobroService;
    }

    // Listar todas las gestiones de cobro
    @GetMapping
    public ResponseEntity<List<GestionCobro>> listar() {
        return ResponseEntity.ok(gestionCobroService.listar());
    }

    // Buscar gestión por ID
    @GetMapping("/{id}")
    public ResponseEntity<GestionCobro> buscar(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                gestionCobroService.buscar(id)
        );
    }

    // Registrar una gestión de cobro
    @PostMapping
    public ResponseEntity<GestionCobro> registrar(
            @RequestBody GestionCobro gestionCobro) {
        GestionCobro nueva =
                gestionCobroService.registrar(gestionCobro);

        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    // Actualizar una gestión de cobro
    @PutMapping("/{id}")
    public ResponseEntity<GestionCobro> actualizar(
            @PathVariable Long id,
            @RequestBody GestionCobro datos) {
        return ResponseEntity.ok(
                gestionCobroService.actualizar(id, datos)
        );
    }

    // Eliminar una gestión de cobro
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {
        gestionCobroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
