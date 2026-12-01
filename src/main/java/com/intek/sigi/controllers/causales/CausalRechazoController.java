package com.intek.sigi.controllers.causales;

import com.intek.sigi.entities.CausalRechazo;
import com.intek.sigi.services.causales.CausalRechazoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/causales-rechazo")
@CrossOrigin(origins = "*")
public class CausalRechazoController {

    private final CausalRechazoService service;

    public CausalRechazoController(CausalRechazoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CausalRechazo> registrar(
            @RequestBody CausalRechazo causal) {
        return ResponseEntity.status(201).body(service.registrar(causal));
    }

    @GetMapping
    public ResponseEntity<List<CausalRechazo>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<CausalRechazo> buscar(
            @PathVariable String codigo) {
        return ResponseEntity.ok(service.buscar(codigo));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<CausalRechazo> actualizar(
            @PathVariable String codigo,
            @RequestBody CausalRechazo causal) {
        return ResponseEntity.ok(service.actualizar(codigo, causal));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> eliminar(
            @PathVariable String codigo) {
        service.eliminar(codigo);
        return ResponseEntity.noContent().build();
    }
}