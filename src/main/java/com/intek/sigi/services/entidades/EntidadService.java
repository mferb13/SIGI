
package com.intek.sigi.services.entidades;

import com.intek.sigi.entities.Entidad;
import com.intek.sigi.repositories.EntidadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EntidadService {

    private final EntidadRepository repository;

    public EntidadService(EntidadRepository repository) {
        this.repository = repository;
    }

    public Entidad registrar(Entidad entidad) {
        validar(entidad);
        entidad.setNombre(entidad.getNombre().trim());
        entidad.setTipo(entidad.getTipo().trim());
        entidad.setMedioRadicacion(entidad.getMedioRadicacion().trim());
        return repository.save(entidad);
    }

    @Transactional(readOnly = true)
    public List<Entidad> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Entidad buscar(Integer id) {
        validarId(id);
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Entidad no encontrada: " + id));
    }

    public Entidad actualizar(Integer id, Entidad datos) {
        validarId(id);
        validar(datos);

        Entidad entidad = buscar(id);

        entidad.setNombre(datos.getNombre().trim());
        entidad.setTipo(datos.getTipo().trim());
        entidad.setMedioRadicacion(datos.getMedioRadicacion().trim());
        entidad.setPortalUrl(datos.getPortalUrl());
        entidad.setCorreoNotificacion(datos.getCorreoNotificacion());
        entidad.setActiva(datos.isActiva());

        return repository.save(entidad);
    }

    public void eliminar(Integer id) {
        Entidad entidad = buscar(id);
        repository.delete(entidad);
    }

    private void validar(Entidad entidad) {
        if (entidad == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }

        if (entidad.getNombre() == null || entidad.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (entidad.getTipo() == null || entidad.getTipo().isBlank()) {
            throw new IllegalArgumentException("El tipo es obligatorio");
        }

        if (entidad.getMedioRadicacion() == null ||
                entidad.getMedioRadicacion().isBlank()) {
            throw new IllegalArgumentException("El medio de radicación es obligatorio");
        }
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID no es válido");
        }
    }
}
