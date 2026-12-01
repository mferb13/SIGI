
package com.intek.sigi.services.licencias;

import com.intek.sigi.entities.Licencia;
import com.intek.sigi.repositories.LicenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LicenciaService {

    private final LicenciaRepository repository;

    public LicenciaService(LicenciaRepository repository) {
        this.repository = repository;
    }

    public Licencia registrar(Licencia licencia) {
        validar(licencia);
        return repository.save(licencia);
    }

    @Transactional(readOnly = true)
    public List<Licencia> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Licencia buscar(Long id) {
        validarId(id);

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Licencia no encontrada: " + id));
    }

    public Licencia actualizar(Long id, Licencia datos) {
        validarId(id);
        validar(datos);

        Licencia licencia = buscar(id);

        licencia.setTipoLicencia(datos.getTipoLicencia().trim());
        licencia.setFechaNacimiento(datos.getFechaNacimiento());
        licencia.setSemanasGestacion(datos.getSemanasGestacion());

        return repository.save(licencia);
    }

    public void eliminar(Long id) {
        Licencia licencia = buscar(id);
        repository.delete(licencia);
    }

    private void validar(Licencia licencia) {
        if (licencia == null) {
            throw new IllegalArgumentException(
                    "Los datos de la licencia son obligatorios");
        }

        if (licencia.getIdCaso() == null ||
                licencia.getIdCaso() <= 0) {
            throw new IllegalArgumentException(
                    "El ID del caso es obligatorio");
        }

        if (licencia.getTipoLicencia() == null ||
                licencia.getTipoLicencia().isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de licencia es obligatorio");
        }

        if (licencia.getTipoLicencia().trim().length() > 30) {
            throw new IllegalArgumentException(
                    "El tipo de licencia no puede superar 30 caracteres");
        }

        if (licencia.getSemanasGestacion() != null &&
                licencia.getSemanasGestacion() <= 0) {
            throw new IllegalArgumentException(
                    "Las semanas de gestación deben ser mayores que cero");
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID de la licencia no es válido");
        }
    }
}
