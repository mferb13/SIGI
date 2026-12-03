
package com.intek.sigi.controllers;

import com.intek.sigi.entities.Licencia;
import com.intek.sigi.repositories.CasoRepository;
import com.intek.sigi.services.licencias.LicenciaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LicenciasController {

    private final LicenciaService licenciaService;
    private final CasoRepository casoRepository;

    public LicenciasController(
            LicenciaService licenciaService,
            CasoRepository casoRepository) {
        this.licenciaService = licenciaService;
        this.casoRepository = casoRepository;
    }

    @GetMapping("/licencias")
    public String licencias(Model model) {
        model.addAttribute("licencias", licenciaService.listar());
        model.addAttribute("casos", casoRepository.findAll());
        model.addAttribute("nuevaLicencia", new Licencia());
        return "licencias";
    }

    @PostMapping("/licencias/registrar")
    public String registrar(
            @ModelAttribute("nuevaLicencia") Licencia licencia,
            RedirectAttributes redirectAttributes) {
        try {
            licenciaService.registrar(licencia);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Licencia registrada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No se pudo registrar la licencia: " + e.getMessage());
        }
        return "redirect:/licencias";
    }

    @PostMapping("/licencias/actualizar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @ModelAttribute Licencia licencia,
            RedirectAttributes redirectAttributes) {
        try {
            licenciaService.actualizar(id, licencia);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Licencia actualizada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No se pudo actualizar la licencia: " + e.getMessage());
        }
        return "redirect:/licencias";
    }

    @PostMapping("/licencias/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            licenciaService.eliminar(id);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Licencia eliminada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No se pudo eliminar la licencia: " + e.getMessage());
        }
        return "redirect:/licencias";
    }
}
