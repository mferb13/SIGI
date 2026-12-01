package com.intek.sigi.services.causales;

import com.intek.sigi.entities.CausalRechazo;
import com.intek.sigi.repositories.CausalRechazoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CausalRechazoService {

    private final CausalRechazoRepository repository;

    public CausalRechazoService(CausalRechazoRepository repository) {
        this.repository = repository;
    }

    public CausalRechazo registrar(CausalRechazo causal) {
        validar(causal);

        String codigo = causal.getCodigo().trim();

        if (repository.existsById(codigo)) {
            throw new IllegalArgumentException(
                    "Ya existe una causal con ese código");
        }

        causal.setCodigo(codigo);
        causal.setDescripcion(causal.getDescripcion().trim());

        return repository.save(causal);
    }

    @Transactional(readOnly = true)
    public List<CausalRechazo> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public CausalRechazo buscar(String codigo) {
        validarCodigo(codigo);

        return repository.findById(codigo.trim())
                .orElseThrow(() ->
                        new RuntimeException("Causal no encontrada"));
    }

    public CausalRechazo actualizar(
            String codigo, CausalRechazo datos) {

        validarCodigo(codigo);
        validar(datos);

        CausalRechazo causal = buscar(codigo);

        causal.setDescripcion(datos.getDescripcion().trim());
        causal.setSubsanable(datos.isSubsanable());

        return repository.save(causal);
    }

    public void eliminar(String codigo) {
        CausalRechazo causal = buscar(codigo);
        repository.delete(causal);
    }

    private void validar(CausalRechazo causal) {
        if (causal == null ||
                causal.getCodigo() == null ||
                causal.getCodigo().isBlank()) {
            throw new IllegalArgumentException(
                    "El código es obligatorio");
        }

        if (causal.getCodigo().trim().length() > 30) {
            throw new IllegalArgumentException(
                    "El código no puede superar 30 caracteres");
        }

        if (causal.getDescripcion() == null ||
                causal.getDescripcion().isBlank()) {
            throw new IllegalArgumentException(
                    "La descripción es obligatoria");
        }

        if (causal.getDescripcion().trim().length() > 255) {
            throw new IllegalArgumentException(
                    "La descripción no puede superar 255 caracteres");
        }
    }

    private void validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El código de la causal es obligatorio");
        }
    }
}