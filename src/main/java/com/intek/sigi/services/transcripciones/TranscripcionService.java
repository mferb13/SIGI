package com.intek.sigi.services.transcripciones;

import com.intek.sigi.entities.Transcripcion;
import com.intek.sigi.repositories.TranscripcionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TranscripcionService {

    private final TranscripcionRepository repository;

    public TranscripcionService(TranscripcionRepository repository) {
        this.repository = repository;
    }

    public Transcripcion registrar(Transcripcion transcripcion) {
        return repository.save(transcripcion);
    }

    @Transactional(readOnly = true)
    public List<Transcripcion> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Transcripcion buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("No se encontró la transcripción con ID: " + id));
    }

    public Transcripcion actualizar(Long id, Transcripcion datos) {
        Transcripcion transcripcion = buscar(id);

        transcripcion.setIdCaso(datos.getIdCaso());
        transcripcion.setFecha(datos.getFecha());
        transcripcion.setMedio(datos.getMedio());
        transcripcion.setNumeroRadicado(datos.getNumeroRadicado());
        transcripcion.setEvidencia(datos.getEvidencia());
        transcripcion.setDentroDePlazo(datos.isDentroDePlazo());

        return repository.save(transcripcion);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}