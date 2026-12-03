
package com.intek.sigi.controllers;

import com.intek.sigi.entities.Caso;
import com.intek.sigi.services.casos.CasoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Controller
public class CasosController {

    private final CasoService casoService;

    public CasosController(CasoService casoService) {
        this.casoService = casoService;
    }

    // Mostrar formulario para registrar un caso
    @GetMapping("/incapacidades/registro")
    public String mostrarFormularioRegistro() {
        return "incapacidades/registro";
    }

    // Listar y filtrar casos
    @GetMapping("/casos")
    public String casos(
            @RequestParam(required = false) String consecutivo,
            @RequestParam(required = false) String colaborador,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) LocalDate fechaInicio,
            @RequestParam(required = false) LocalDate fechaFin,
            Model model) {

        List<Caso> casos = casoService.filtrarCasos(
                consecutivo,
                colaborador,
                tipo,
                estado,
                fechaInicio,
                fechaFin
        );

        model.addAttribute("casos", casos);
        model.addAttribute("totalCasos", casos.size());

        model.addAttribute("radicados",
                contarPorEstado(casos, "RADICADO"));

        model.addAttribute("enRevision",
                contarPorEstado(casos, "EN REVISION"));

        model.addAttribute("aprobados",
                contarPorEstado(casos, "APROBADO", "APROBADOS"));

        model.addAttribute("rechazados",
                contarPorEstado(casos, "RECHAZADO", "RECHAZADOS"));

        model.addAttribute("pendientes",
                contarPorEstado(casos, "PENDIENTE", "PENDIENTES"));

        return "casos";
    }

    // Contar casos según su estado
    private long contarPorEstado(List<Caso> casos, String... estados) {

        return casos.stream()
                .filter(caso -> caso.getEstado() != null)
                .filter(caso -> {
                    String actual = normalizar(caso.getEstado());

                    for (String permitido : estados) {
                        if (actual.equals(normalizar(permitido))) {
                            return true;
                        }
                    }

                    return false;
                })
                .count();
    }

    // Normalizar textos para comparar estados
    private String normalizar(String texto) {

        return Normalizer.normalize(
                texto.trim().toUpperCase(Locale.ROOT),
                Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "");
    }
}
