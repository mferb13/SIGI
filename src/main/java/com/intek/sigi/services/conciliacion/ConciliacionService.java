
package com.intek.sigi.services.conciliacion;

import com.intek.sigi.entities.Conciliacion;
import com.intek.sigi.repositories.ConciliacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ConciliacionService {

    private final ConciliacionRepository repository;

    public ConciliacionService(ConciliacionRepository repository) {
        this.repository = repository;
    }

    public Conciliacion registrar(Conciliacion conciliacion) {
        return repository.save(conciliacion);
    }

    @Transactional(readOnly = true)
    public List<Conciliacion> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Conciliacion buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("No se encontró la conciliación: " + id));
    }

    public Conciliacion actualizar(Long id, Conciliacion datos) {
        Conciliacion actual = buscar(id);

        actual.setIdEntidad(datos.getIdEntidad());
        actual.setPeriodo(datos.getPeriodo());
        actual.setFecha(datos.getFecha());
        actual.setEstado(datos.getEstado());
        actual.setTotalPagado(datos.getTotalPagado());
        actual.setDiferencia(datos.getDiferencia());

        return repository.save(actual);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
