
package com.intek.sigi.services.documentos;

import com.intek.sigi.entities.Documento;
import com.intek.sigi.repositories.DocumentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DocumentoService {

    private final DocumentoRepository repository;

    public DocumentoService(DocumentoRepository repository) {
        this.repository = repository;
    }

    public Documento registrar(Documento documento) {
        validar(documento);
        return repository.save(documento);
    }

    @Transactional(readOnly = true)
    public List<Documento> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Documento buscar(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID no es válido");
        }

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Documento no encontrado: " + id));
    }

    public Documento actualizar(Long id, Documento datos) {
        validar(datos);

        Documento documento = buscar(id);

        documento.setIdCaso(datos.getIdCaso());
        documento.setNombreArchivo(datos.getNombreArchivo());
        documento.setTipo(datos.getTipo());
        documento.setEsOriginal(datos.isEsOriginal());
        documento.setRecibido(datos.isRecibido());
        documento.setFechaCarga(datos.getFechaCarga());
        documento.setRuta(datos.getRuta());

        return repository.save(documento);
    }

    public void eliminar(Long id) {
        Documento documento = buscar(id);
        repository.delete(documento);
    }

    private void validar(Documento documento) {
        if (documento == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }

        if (documento.getIdCaso() == null || documento.getIdCaso() <= 0) {
            throw new IllegalArgumentException("El ID del caso es obligatorio");
        }

        if (documento.getNombreArchivo() == null ||
                documento.getNombreArchivo().isBlank()) {
            throw new IllegalArgumentException("El nombre del archivo es obligatorio");
        }

        if (documento.getTipo() == null || documento.getTipo().isBlank()) {
            throw new IllegalArgumentException("El tipo de documento es obligatorio");
        }
    }
}
