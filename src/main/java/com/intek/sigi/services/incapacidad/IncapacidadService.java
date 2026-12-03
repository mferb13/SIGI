
package com.intek.sigi.services.incapacidad;

import com.intek.sigi.entities.Caso;
import com.intek.sigi.entities.Incapacidad;
import com.intek.sigi.repositories.CasoRepository;
import com.intek.sigi.repositories.IncapacidadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class IncapacidadService {

    private final IncapacidadRepository repository;
    private final CasoRepository casoRepository;

    public IncapacidadService(
            IncapacidadRepository repository,
            CasoRepository casoRepository) {
        this.repository = repository;
        this.casoRepository = casoRepository;
    }

    public Incapacidad registrar(Incapacidad incapacidad) {
        validar(incapacidad);

        Long idCaso = incapacidad.getCaso() != null
                ? incapacidad.getCaso().getIdCaso()
                : incapacidad.getIdCaso();

        if (idCaso == null || idCaso <= 0) {
            throw new IllegalArgumentException(
                    "El ID del caso es obligatorio");
        }

        Caso caso = casoRepository.findById(idCaso)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Caso no encontrado: " + idCaso));

        // La relación @MapsId asigna el ID automáticamente.
        incapacidad.setCaso(caso);
        incapacidad.setOrigen(incapacidad.getOrigen().trim());

        return repository.save(incapacidad);
    }

    @Transactional(readOnly = true)
    public List<Incapacidad> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Incapacidad buscar(Long id) {
        validarId(id);

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Incapacidad no encontrada: " + id));
    }

    public Incapacidad actualizar(Long id, Incapacidad datos) {
        validarId(id);
        validar(datos);

        Incapacidad incapacidad = buscar(id);

        incapacidad.setOrigen(datos.getOrigen().trim());
        incapacidad.setEsProrroga(datos.isEsProrroga());

        return repository.save(incapacidad);
    }

    public void eliminar(Long id) {
        Incapacidad incapacidad = buscar(id);
        repository.delete(incapacidad);
    }

    private void validar(Incapacidad incapacidad) {
        if (incapacidad == null) {
            throw new IllegalArgumentException(
                    "Los datos son obligatorios");
        }

        if (incapacidad.getOrigen() == null
                || incapacidad.getOrigen().isBlank()) {
            throw new IllegalArgumentException(
                    "El origen es obligatorio");
        }

        if (incapacidad.getOrigen().trim().length() > 30) {
            throw new IllegalArgumentException(
                    "El origen no puede superar 30 caracteres");
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID no es válido");
        }
    }
}
