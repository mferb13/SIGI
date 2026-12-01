
package com.intek.sigi.services.transcripciones;

import com.intek.sigi.entities.PlazoTranscripcion;
import com.intek.sigi.repositories.PlazoTranscripcionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PlazoTranscripcionService {

    private final PlazoTranscripcionRepository repository;

    public PlazoTranscripcionService(PlazoTranscripcionRepository repository) {
        this.repository = repository;
    }

    public PlazoTranscripcion registrar(PlazoTranscripcion plazo) {
        validar(plazo);

        if (repository.findByIdEntidadAndCodigoTipoNovedad(
                plazo.getIdEntidad(),
                plazo.getCodigoTipoNovedad().trim()).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un plazo para esta entidad y tipo de novedad");
        }

        normalizar(plazo);
        return repository.save(plazo);
    }

    @Transactional(readOnly = true)
    public List<PlazoTranscripcion> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public PlazoTranscripcion buscar(Long id) {
        validarId(id);

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Plazo no encontrado: " + id));
    }

    public PlazoTranscripcion actualizar(Long id, PlazoTranscripcion datos) {
        validarId(id);
        validar(datos);

        PlazoTranscripcion plazo = buscar(id);

        repository.findByIdEntidadAndCodigoTipoNovedad(
                datos.getIdEntidad(),
                datos.getCodigoTipoNovedad().trim()
        ).ifPresent(existente -> {
            if (!existente.getIdPlazo().equals(id)) {
                throw new IllegalArgumentException(
                        "Ya existe un plazo para esta entidad y tipo de novedad");
            }
        });

        plazo.setIdEntidad(datos.getIdEntidad());
        plazo.setCodigoTipoNovedad(datos.getCodigoTipoNovedad().trim());
        plazo.setValor(datos.getValor());
        plazo.setUnidad(datos.getUnidad().trim());
        plazo.setObservacion(datos.getObservacion());

        return repository.save(plazo);
    }

    public void eliminar(Long id) {
        PlazoTranscripcion plazo = buscar(id);
        repository.delete(plazo);
    }

    private void validar(PlazoTranscripcion plazo) {
        if (plazo == null) {
            throw new IllegalArgumentException("Los datos del plazo son obligatorios");
        }

        if (plazo.getIdEntidad() == null || plazo.getIdEntidad() <= 0) {
            throw new IllegalArgumentException("La entidad es obligatoria");
        }

        if (plazo.getCodigoTipoNovedad() == null ||
                plazo.getCodigoTipoNovedad().isBlank()) {
            throw new IllegalArgumentException("El tipo de novedad es obligatorio");
        }

        if (plazo.getValor() == null || plazo.getValor() <= 0) {
            throw new IllegalArgumentException("El valor debe ser mayor que cero");
        }

        if (plazo.getUnidad() == null || plazo.getUnidad().isBlank()) {
            throw new IllegalArgumentException("La unidad es obligatoria");
        }
    }

    private void normalizar(PlazoTranscripcion plazo) {
        plazo.setCodigoTipoNovedad(plazo.getCodigoTipoNovedad().trim());
        plazo.setUnidad(plazo.getUnidad().trim());
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID del plazo no es válido");
        }
    }
}
