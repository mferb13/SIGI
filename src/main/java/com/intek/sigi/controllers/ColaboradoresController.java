
package com.intek.sigi.controllers;

import com.intek.sigi.entities.Colaborador;
import com.intek.sigi.services.usuarios.ColaboradorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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
}
