
package com.intek.sigi.services.documentos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class DocumentoArchivoService {

    private final Path directorio;

    public DocumentoArchivoService(
            @Value("${sigi.documentos.directorio:uploads/documentos}")
            String rutaDirectorio) {

        this.directorio = Path.of(rutaDirectorio)
                .toAbsolutePath()
                .normalize();
    }

    public String guardar(MultipartFile archivo) throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar un archivo.");
        }

        String nombreOriginal = archivo.getOriginalFilename();

        if (nombreOriginal == null ||
                !nombreOriginal.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException(
                    "Solo se permiten archivos PDF.");
        }

        Files.createDirectories(directorio);

        String nombreGuardado = UUID.randomUUID() + ".pdf";

        Path destino = directorio.resolve(nombreGuardado).normalize();

        if (!destino.startsWith(directorio)) {
            throw new SecurityException("Ruta de archivo no permitida.");
        }

        Files.copy(archivo.getInputStream(), destino);

        return nombreGuardado;
    }

    public Path obtenerRuta(String nombreArchivo) {

        if (nombreArchivo == null ||
                !nombreArchivo.matches("[a-fA-F0-9-]+\\.pdf")) {
            throw new IllegalArgumentException(
                    "Nombre de archivo no válido.");
        }

        Path archivo = directorio.resolve(nombreArchivo).normalize();

        if (!archivo.startsWith(directorio)) {
            throw new SecurityException("Ruta no permitida.");
        }

        return archivo;
    }

    public void eliminar(String nombreArchivo) throws IOException {

        Path archivo = obtenerRuta(nombreArchivo);
        Files.deleteIfExists(archivo);
    }
}
