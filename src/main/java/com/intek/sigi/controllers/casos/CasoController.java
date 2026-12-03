
package com.intek.sigi.controllers.casos;

import com.intek.sigi.entities.Caso;
import com.intek.sigi.services.casos.CasoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/casos")
@CrossOrigin(origins = "*")
public class CasoController {

    private final CasoService casoService;

    public CasoController(CasoService casoService) {
        this.casoService = casoService;
    }

    // Registrar caso
    @PostMapping
    public ResponseEntity<Caso> registrar(@RequestBody Caso caso) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(casoService.registrarCaso(caso));
    }

    // Listar casos o buscar por consecutivo
    @GetMapping
    public ResponseEntity<List<Caso>> listar(
            @RequestParam(required = false) String consecutivo) {

        if (consecutivo != null && !consecutivo.isBlank()) {
            return ResponseEntity.ok(
                    casoService.buscarPorConsecutivo(consecutivo));
        }

        return ResponseEntity.ok(casoService.listarCasos());
    }

    // Consultar caso por ID
    @GetMapping("/{id}")
    public ResponseEntity<Caso> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(casoService.buscarCaso(id));
    }

    // Actualizar caso
    @PutMapping("/{id}")
    public ResponseEntity<Caso> actualizar(
            @PathVariable Long id,
            @RequestBody Caso caso) {

        return ResponseEntity.ok(
                casoService.actualizarCaso(id, caso));
    }

    // Eliminar caso
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        casoService.eliminarCaso(id);
        return ResponseEntity.noContent().build();
    }
}
