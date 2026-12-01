
package com.intek.sigi.controllers.historial;

import com.intek.sigi.entities.HistorialEstado;
import com.intek.sigi.services.historial.HistorialEstadoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/casos")
public class HistorialEstadoController {

    private final HistorialEstadoService service;

    public HistorialEstadoController(HistorialEstadoService service) {
        this.service = service;
    }

    @GetMapping("/{idCaso}/historial")
    public List<HistorialEstado> consultarHistorial(
            @PathVariable Long idCaso) {
        return service.consultarPorCaso(idCaso);
    }
}
