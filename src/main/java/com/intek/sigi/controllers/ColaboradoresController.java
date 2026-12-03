
package com.intek.sigi.controllers;

import com.intek.sigi.entities.Colaborador;
import com.intek.sigi.services.usuarios.ColaboradorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ColaboradoresController {

    private final ColaboradorService colaboradorService;

    public ColaboradoresController(ColaboradorService colaboradorService) {
        this.colaboradorService = colaboradorService;
    }

    @GetMapping("/colaboradores")
    public String colaboradores(Model model) {
        model.addAttribute("colaboradores", colaboradorService.listarTodos());
        return "colaboradores";
    }

    @GetMapping("/colaboradores/nuevo")
    public String nuevoColaborador(Model model) {
        model.addAttribute("colaborador", new Colaborador());
        return "nuevo-colaborador";
    }

    @PostMapping("/colaboradores/guardar")
    public String guardarColaborador(
            @ModelAttribute Colaborador colaborador,
            RedirectAttributes redirectAttributes) {

        String documento = colaborador.getDocumento();

        if (documento == null || documento.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "error", "El documento es obligatorio.");
            return "redirect:/colaboradores/nuevo";
        }

        documento = documento.trim();
        colaborador.setDocumento(documento);

        if (colaboradorService.buscarPorDocumento(documento).isPresent()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Ya existe un colaborador con ese documento.");
            return "redirect:/colaboradores/nuevo";
        }

        colaborador.setActivo(true);
        colaboradorService.guardar(colaborador);

        redirectAttributes.addFlashAttribute(
                "mensaje", "Colaborador registrado correctamente.");

        return "redirect:/colaboradores";
    }

    @GetMapping("/colaboradores/editar/{id}")
    public String editarColaborador(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Colaborador colaborador = colaboradorService.buscarPorId(id)
                .orElse(null);

        if (colaborador == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se encontró el colaborador.");
            return "redirect:/colaboradores";
        }

        model.addAttribute("colaborador", colaborador);
        return "nuevo-colaborador";
    }

    @PostMapping("/colaboradores/actualizar")
    public String actualizarColaborador(
            @ModelAttribute Colaborador datos,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (datos.getIdColaborador() == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se identificó el colaborador.");
            return "redirect:/colaboradores";
        }

        Colaborador existente = colaboradorService
                .buscarPorId(datos.getIdColaborador())
                .orElse(null);

        if (existente == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se encontró el colaborador.");
            return "redirect:/colaboradores";
        }

        if (datos.getDocumento() == null ||
                datos.getDocumento().isBlank()) {
            model.addAttribute("colaborador", datos);
            model.addAttribute("error", "El documento es obligatorio.");
            return "nuevo-colaborador";
        }

        String documento = datos.getDocumento().trim();

        boolean documentoDuplicado = colaboradorService
                .buscarPorDocumento(documento)
                .filter(c -> !c.getIdColaborador()
                        .equals(existente.getIdColaborador()))
                .isPresent();

        if (documentoDuplicado) {
            model.addAttribute("colaborador", datos);
            model.addAttribute(
                    "error", "Ese documento ya pertenece a otro colaborador.");
            return "nuevo-colaborador";
        }

        existente.setDocumento(documento);
        existente.setNombreCompleto(datos.getNombreCompleto());
        existente.setCargo(datos.getCargo());
        existente.setArea(datos.getArea());
        existente.setCorreo(datos.getCorreo());

        colaboradorService.actualizar(existente);

        redirectAttributes.addFlashAttribute(
                "mensaje", "Colaborador actualizado correctamente.");

        return "redirect:/colaboradores";
    }
}
