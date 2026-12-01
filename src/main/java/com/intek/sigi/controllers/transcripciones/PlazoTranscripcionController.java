package com.intek.sigi.controllers.transcripciones;

import com.intek.sigi.entities.PlazoTranscripcion;
import com.intek.sigi.services.transcripciones.PlazoTranscripcionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plazos-transcripcion")
@CrossOrigin(origins = "*")
public class PlazoTranscripcionController {

    private final PlazoTranscripcionService service;

    public PlazoTranscripcionController(PlazoTranscripcionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlazoTranscripcion registrar(@RequestBody PlazoTranscripcion plazo) {
        return service.registrar(plazo);
    }

    @GetMapping
    public List<PlazoTranscripcion> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PlazoTranscripcion buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    public PlazoTranscripcion actualizar(
            @PathVariable Long id,
            @RequestBody PlazoTranscripcion plazo) {
        return service.actualizar(id, plazo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}