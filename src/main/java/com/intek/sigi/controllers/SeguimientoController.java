
package com.intek.sigi.controllers;

import com.intek.sigi.entities.Caso;
import com.intek.sigi.services.casos.CasoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SeguimientoController {

    private final CasoService casoService;

    public SeguimientoController(CasoService casoService) {
        this.casoService = casoService;
    }

    @GetMapping("/seguimiento")
    public String seguimiento(
            @RequestParam(required = false) String consecutivo,
            @RequestParam(required = false) String numeroCaso,
            Model model) {

        String busqueda = consecutivo;

        if (busqueda == null || busqueda.isBlank()) {
            busqueda = numeroCaso;
        }

        List<Caso> casos;

        if (busqueda == null || busqueda.isBlank()) {
            casos = casoService.listarCasos();
        } else {
            casos = casoService.buscarPorConsecutivo(busqueda.trim());
        }

        Caso caso = casos.isEmpty() ? null : casos.get(0);

        model.addAttribute("casos", casos);
        model.addAttribute("caso", caso);
        model.addAttribute("consecutivoBuscado",
                busqueda == null ? "" : busqueda.trim());

        if (caso == null) {
            model.addAttribute("mensaje",
                    "No se encontró ningún caso con ese número.");
        }

        return "seguimiento";
    }
}
