package com.intek.sigi.controllers.incapacidad;

import com.intek.sigi.entities.Incapacidad;
import com.intek.sigi.services.incapacidad.IncapacidadService;
import com.intek.sigi.services.incapacidad.RegistroIncapacidadService;
import com.intek.sigi.services.incapacidad.RegistroIncapacidadRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incapacidades")
@CrossOrigin(origins = "*")
public class IncapacidadController {

    private final IncapacidadService service;
    private final RegistroIncapacidadService registroService;

    public IncapacidadController(
            IncapacidadService service,
            RegistroIncapacidadService registroService) {
        this.service = service;
        this.registroService = registroService;
    }

    @PostMapping("/registrar-completo")
    public ResponseEntity<Incapacidad> registrarCompleto(
            @RequestBody RegistroIncapacidadRequest datos) {

        Incapacidad incapacidad = registroService.registrar(
                datos.getDocumento(),
                datos.getConsecutivo(),
                datos.getCodigoTipoNovedad(),
                datos.getFechaExpedicion(),
                datos.getFechaInicio(),
                datos.getFechaFin(),
                datos.getDias(),
                datos.getOrigen(),
                datos.isEsProrroga()
        );

        return ResponseEntity.status(201).body(incapacidad);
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
    public ResponseEntity<Incapacidad> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Incapacidad> actualizar(
            @PathVariable Long id,
            @RequestBody Incapacidad incapacidad) {
        return ResponseEntity.ok(service.actualizar(id, incapacidad));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}