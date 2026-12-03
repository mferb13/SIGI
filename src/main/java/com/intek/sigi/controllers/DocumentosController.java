
package com.intek.sigi.controllers;

import com.intek.sigi.repositories.CasoRepository;
import com.intek.sigi.services.documentos.DocumentoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DocumentosController {

    private final DocumentoService documentoService;
    private final CasoRepository casoRepository;

    public DocumentosController(
            DocumentoService documentoService,
            CasoRepository casoRepository) {
        this.documentoService = documentoService;
        this.casoRepository = casoRepository;
    }

    @GetMapping("/documentos")
    public String documentos(Model model) {

        model.addAttribute("documentos", documentoService.listar());
        model.addAttribute("casos", casoRepository.findAll());

        return "documentos";
    }
}
