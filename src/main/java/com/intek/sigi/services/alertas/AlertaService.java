
package com.intek.sigi.services.alertas;

import com.intek.sigi.entities.Alerta;
import com.intek.sigi.entities.Caso;
import com.intek.sigi.repositories.AlertaRepository;
import com.intek.sigi.repositories.CasoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AlertaService {

    private final AlertaRepository repository;
    private final CasoRepository casoRepository;

    public AlertaService(AlertaRepository repository,
                         CasoRepository casoRepository) {
        this.repository = repository;
        this.casoRepository = casoRepository;
    }

    @Transactional(readOnly = true)
    public List<Alerta> listarPendientes() {
        return repository.findByAtendidaFalse();
    }

    @Transactional(readOnly = true)
    public List<Alerta> listarPorCaso(Long idCaso) {
        validarId(idCaso);
        return repository.findByIdCaso(idCaso);
    }

    public Alerta generar(Long idCaso, String tipo, Integer prioridad) {
        validarId(idCaso);

        if (!casoRepository.existsById(idCaso)) {
            throw new RuntimeException("No existe el caso: " + idCaso);
        }

        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo de alerta es obligatorio");
        }

        if (prioridad == null || prioridad < 1) {
            throw new IllegalArgumentException("La prioridad debe ser mayor que cero");
        }

        if (repository.existsByIdCasoAndTipoAndAtendidaFalse(idCaso, tipo.trim())) {
            throw new IllegalArgumentException(
                    "Ya existe una alerta pendiente de este tipo para el caso");
        }

        Alerta alerta = new Alerta();
        alerta.setIdCaso(idCaso);
        alerta.setTipo(tipo.trim());
        alerta.setGeneradaEl(LocalDateTime.now());
        alerta.setPrioridad(prioridad);
        alerta.setAtendida(false);
        alerta.setEscalada(false);

        return repository.save(alerta);
    }

    public void generarAlertasVencimiento() {
        LocalDate hoy = LocalDate.now();

        List<Caso> casos = casoRepository.findAll();

        for (Caso caso : casos) {
            if (caso.getFechaLimiteTranscripcion() == null) {
                continue;
            }

            if ("Transcrita".equalsIgnoreCase(caso.getEstado())) {
                continue;
            }

            if (!caso.getFechaLimiteTranscripcion().isAfter(hoy)) {
                int prioridad =
                        caso.getFechaLimiteTranscripcion().isBefore(hoy) ? 2 : 1;

                String tipo = "VENCIMIENTO_TRANSCRIPCION";

                if (!repository.existsByIdCasoAndTipoAndAtendidaFalse(
                        caso.getIdCaso(), tipo)) {
                    generar(caso.getIdCaso(), tipo, prioridad);
                }
            }
        }
    }

    public Alerta atender(Long idAlerta) {
        validarId(idAlerta);

        Alerta alerta = repository.findById(idAlerta)
                .orElseThrow(() ->
                        new RuntimeException("No se encontró la alerta: " + idAlerta));

        alerta.setAtendida(true);
        alerta.setAtendidaEl(LocalDateTime.now());

        return repository.save(alerta);
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero");
        }
    }
}
