
package com.intek.sigi.controllers.documentos;

import com.intek.sigi.entities.Documento;
import com.intek.sigi.services.documentos.DocumentoService;
import com.intek.sigi.services.documentos.DocumentoArchivoService;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/documentos")
@CrossOrigin(origins = "*")
public class DocumentoController {

    private final DocumentoService service;
    private final DocumentoArchivoService archivoService;

    public DocumentoController(
            DocumentoService service,
            DocumentoArchivoService archivoService) {
        this.service = service;
        this.archivoService = archivoService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Documento> registrar(
            @ModelAttribute Documento documento,
            @RequestParam("archivo") org.springframework.web.multipart.MultipartFile archivo) {

        Documento registrado = service.registrar(documento, archivo);
        return ResponseEntity.status(201).body(registrado);
    }

    @GetMapping
    public ResponseEntity<List<Documento>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Documento> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @GetMapping("/{id}/archivo")
    public ResponseEntity<Resource> visualizar(@PathVariable Long id) throws Exception {
        Documento documento = service.buscar(id);
        Path ruta = archivoService.obtenerRuta(documento.getRuta());

        if (!Files.exists(ruta)) {
            return ResponseEntity.notFound().build();
        }

        Resource archivo = new UrlResource(ruta.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(documento.getNombreArchivo())
                                .build().toString())
                .body(archivo);
    }

    @GetMapping("/{id}/descargar")
    public ResponseEntity<Resource> descargar(@PathVariable Long id) throws Exception {
        Documento documento = service.buscar(id);
        Path ruta = archivoService.obtenerRuta(documento.getRuta());

        if (!Files.exists(ruta)) {
            return ResponseEntity.notFound().build();
        }

        Resource archivo = new UrlResource(ruta.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(documento.getNombreArchivo())
                                .build().toString())
                .body(archivo);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Documento> actualizar(
            @PathVariable Long id,
            @ModelAttribute Documento documento,
            @RequestParam(value = "archivo", required = false)
            org.springframework.web.multipart.MultipartFile archivo) {

        return ResponseEntity.ok(service.actualizar(id, documento, archivo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
