
package com.intek.sigi.services.historial;

import com.intek.sigi.entities.HistorialEstado;
import com.intek.sigi.repositories.HistorialEstadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class HistorialEstadoService {

    private final HistorialEstadoRepository repository;

    public HistorialEstadoService(HistorialEstadoRepository repository) {
        this.repository = repository;
    }

    public HistorialEstado registrarCambio(
            Long idCaso,
            String estadoAnterior,
            String estadoNuevo) {

        if (idCaso == null || idCaso <= 0) {
            throw new IllegalArgumentException("El ID del caso no es válido");
        }

        if (estadoNuevo == null || estadoNuevo.isBlank()) {
            throw new IllegalArgumentException("El nuevo estado es obligatorio");
        }

        HistorialEstado historial = new HistorialEstado();
        historial.setIdCaso(idCaso);
        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(estadoNuevo.trim());
        historial.setFechaCambio(LocalDateTime.now());

        return repository.save(historial);
    }

    @Transactional(readOnly = true)
    public List<HistorialEstado> consultarPorCaso(Long idCaso) {

        if (idCaso == null || idCaso <= 0) {
            throw new IllegalArgumentException("El ID del caso no es válido");
        }

        return repository.findByIdCasoOrderByFechaCambioDesc(idCaso);
    }
}
