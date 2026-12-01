package com.intek.sigi.services.rechazos;

import com.intek.sigi.entities.Rechazo;
import com.intek.sigi.repositories.RechazoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RechazoService {

    private final RechazoRepository repository;

    public RechazoService(RechazoRepository repository) {
        this.repository = repository;
    }

    public Rechazo registrar(Rechazo rechazo) {
        validar(rechazo);
        return repository.save(rechazo);
    }

    @Transactional(readOnly = true)
    public List<Rechazo> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Rechazo buscar(Long id) {
        validarId(id);

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Rechazo no encontrado: " + id));
    }

    public Rechazo actualizar(Long id, Rechazo datos) {
        validarId(id);
        validar(datos);

        Rechazo rechazo = buscar(id);

        rechazo.setIdCaso(datos.getIdCaso());
        rechazo.setCodigoCausal(datos.getCodigoCausal());
        rechazo.setFecha(datos.getFecha());
        rechazo.setSubsanable(datos.isSubsanable());
        rechazo.setAccion(datos.getAccion());
        rechazo.setResultado(datos.getResultado());

        return repository.save(rechazo);
    }

    public void eliminar(Long id) {
        Rechazo rechazo = buscar(id);
        repository.delete(rechazo);
    }

    private void validar(Rechazo rechazo) {
        if (rechazo == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }

        if (rechazo.getIdCaso() == null || rechazo.getIdCaso() <= 0) {
            throw new IllegalArgumentException("El ID del caso no es válido");
        }

        if (rechazo.getFecha() == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }

        if (rechazo.getAccion() != null && rechazo.getAccion().length() > 255) {
            throw new IllegalArgumentException("La acción supera 255 caracteres");
        }

        if (rechazo.getResultado() != null && rechazo.getResultado().length() > 255) {
            throw new IllegalArgumentException("El resultado supera 255 caracteres");
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID no es válido");
        }
    }
}