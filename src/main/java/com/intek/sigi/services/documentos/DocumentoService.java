
package com.intek.sigi.services.documentos;

import com.intek.sigi.entities.Documento;
import com.intek.sigi.repositories.CasoRepository;
import com.intek.sigi.repositories.DocumentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DocumentoService {

    private final DocumentoRepository repository;
    private final CasoRepository casoRepository;
    private final DocumentoArchivoService archivoService;

    public DocumentoService(
            DocumentoRepository repository,
            CasoRepository casoRepository,
            DocumentoArchivoService archivoService) {

        this.repository = repository;
        this.casoRepository = casoRepository;
        this.archivoService = archivoService;
    }

    // REGISTRAR DOCUMENTO CON ARCHIVO
    public Documento registrar(
            Documento documento,
            MultipartFile archivo) {

        validar(documento);
        validarCaso(documento.getIdCaso());

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un archivo PDF.");
        }

        String rutaGuardada = null;

        try {
            String nombreOriginal = archivo.getOriginalFilename();

            rutaGuardada = archivoService.guardar(archivo);

            documento.setNombreArchivo(nombreOriginal);
            documento.setRuta(rutaGuardada);
            documento.setFechaCarga(LocalDateTime.now());

            return repository.save(documento);

        } catch (Exception e) {

            if (rutaGuardada != null) {
                eliminarArchivoFisico(rutaGuardada);
            }

            throw new RuntimeException(
                    "No se pudo registrar el documento: " + e.getMessage(), e);
        }
    }

    // LISTAR DOCUMENTOS
    @Transactional(readOnly = true)
    public List<Documento> listar() {
        return repository.findAll();
    }

    // BUSCAR DOCUMENTO
    @Transactional(readOnly = true)
    public Documento buscar(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID no es válido.");
        }

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Documento no encontrado: " + id));
    }

    // ACTUALIZAR DOCUMENTO
    public Documento actualizar(
            Long id,
            Documento datos,
            MultipartFile nuevoArchivo) {

        validar(datos);
        validarCaso(datos.getIdCaso());

        Documento documento = buscar(id);
        String rutaAnterior = documento.getRuta();
        String rutaNueva = null;

        try {

            documento.setIdCaso(datos.getIdCaso());
            documento.setTipo(datos.getTipo());
            documento.setEsOriginal(datos.isEsOriginal());
            documento.setRecibido(datos.isRecibido());

            if (nuevoArchivo != null && !nuevoArchivo.isEmpty()) {

                rutaNueva = archivoService.guardar(nuevoArchivo);

                documento.setNombreArchivo(
                        nuevoArchivo.getOriginalFilename());

                documento.setRuta(rutaNueva);
                documento.setFechaCarga(LocalDateTime.now());
            }

            Documento actualizado = repository.save(documento);

            if (rutaNueva != null && rutaAnterior != null) {
                eliminarArchivoFisico(rutaAnterior);
            }

            return actualizado;

        } catch (Exception e) {

            if (rutaNueva != null) {
                eliminarArchivoFisico(rutaNueva);
            }

            throw new RuntimeException(
                    "No se pudo actualizar el documento: "
                            + e.getMessage(), e);
        }
    }

    // CONSERVAR ACTUALIZACIÓN SIN REEMPLAZAR EL ARCHIVO
    public Documento actualizar(Long id, Documento datos) {
        return actualizar(id, datos, null);
    }

    // ELIMINAR DOCUMENTO
    public void eliminar(Long id) {

        Documento documento = buscar(id);

        repository.delete(documento);

        if (documento.getRuta() != null) {
            eliminarArchivoFisico(documento.getRuta());
        }
    }

    // COMPROBAR QUE EL CASO EXISTA
    private void validarCaso(Long idCaso) {

        if (!casoRepository.existsById(idCaso)) {
            throw new IllegalArgumentException(
                    "El caso seleccionado no existe.");
        }
    }

    // VALIDACIONES
    private void validar(Documento documento) {

        if (documento == null) {
            throw new IllegalArgumentException(
                    "Los datos del documento son obligatorios.");
        }

        if (documento.getIdCaso() == null ||
                documento.getIdCaso() <= 0) {
            throw new IllegalArgumentException(
                    "El ID del caso es obligatorio.");
        }

        if (documento.getNombreArchivo() == null ||
                documento.getNombreArchivo().isBlank()) {

            // En el registro con archivo, el nombre se asigna después.
            // Se permite que llegue vacío si todavía no se ha cargado.
        }

        if (documento.getTipo() == null ||
                documento.getTipo().isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de documento es obligatorio.");
        }

        if (documento.getTipo().length() > 50) {
            throw new IllegalArgumentException(
                    "El tipo de documento no puede superar 50 caracteres.");
        }
    }

    // ELIMINAR ARCHIVO FÍSICO
    private void eliminarArchivoFisico(String nombreArchivo) {

        try {
            archivoService.eliminar(nombreArchivo);
        } catch (IOException e) {
            throw new RuntimeException(
                    "No se pudo eliminar el archivo físico.", e);
        }
    }
}
