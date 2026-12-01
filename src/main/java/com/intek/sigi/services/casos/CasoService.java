
package com.intek.sigi.services.casos;

import com.intek.sigi.entities.Caso;
import com.intek.sigi.repositories.CasoRepository;
import com.intek.sigi.services.historial.HistorialEstadoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CasoService {

    private final CasoRepository casoRepository;
    private final HistorialEstadoService historialEstadoService;

    public CasoService(
            CasoRepository casoRepository,
            HistorialEstadoService historialEstadoService) {
        this.casoRepository = casoRepository;
        this.historialEstadoService = historialEstadoService;
    }

    public Caso registrarCaso(Caso caso) {
        validarCaso(caso);
        normalizarTextos(caso);
        return casoRepository.save(caso);
    }

    @Transactional(readOnly = true)
    public List<Caso> listarCasos() {
        return casoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Caso buscarCaso(Long id) {
        validarId(id);

        return casoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("No se encontró el caso con ID: " + id));
    }

    public Caso actualizarCaso(Long id, Caso datos) {
        validarId(id);
        validarCaso(datos);
        normalizarTextos(datos);

        Caso caso = buscarCaso(id);

        String estadoAnterior = caso.getEstado();
        String estadoNuevo = datos.getEstado();

        caso.setConsecutivo(datos.getConsecutivo());
        caso.setFechaRecepcion(datos.getFechaRecepcion());
        caso.setFechaRegistro(datos.getFechaRegistro());
        caso.setCanalRecepcion(datos.getCanalRecepcion());
        caso.setFechaInicio(datos.getFechaInicio());
        caso.setFechaFin(datos.getFechaFin());
        caso.setDias(datos.getDias());
        caso.setEstado(datos.getEstado());
        caso.setFechaLimiteTranscripcion(datos.getFechaLimiteTranscripcion());
        caso.setRegistroTardio(datos.isRegistroTardio());
        caso.setValorLiquidado(datos.getValorLiquidado());
        caso.setSaldo(datos.getSaldo());
        caso.setCodigoTipoNovedad(datos.getCodigoTipoNovedad());

        Caso casoActualizado = casoRepository.save(caso);

        if (!estadoAnterior.equalsIgnoreCase(estadoNuevo)) {
            historialEstadoService.registrarCambio(
                    id,
                    estadoAnterior,
                    estadoNuevo
            );
        }

        return casoActualizado;
    }

    public void eliminarCaso(Long id) {
        Caso caso = buscarCaso(id);
        casoRepository.delete(caso);
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID del caso no es válido");
        }
    }

    private void normalizarTextos(Caso caso) {
        caso.setCanalRecepcion(caso.getCanalRecepcion().trim());
        caso.setEstado(caso.getEstado().trim());
        caso.setCodigoTipoNovedad(caso.getCodigoTipoNovedad().trim());
    }

    private void validarCaso(Caso caso) {
        if (caso == null) {
            throw new IllegalArgumentException(
                    "Los datos del caso son obligatorios");
        }

        if (caso.getFechaRecepcion() == null ||
                caso.getFechaRegistro() == null ||
                caso.getFechaInicio() == null ||
                caso.getFechaFin() == null) {
            throw new IllegalArgumentException(
                    "Las fechas obligatorias no pueden estar vacías");
        }

        if (caso.getFechaFin().isBefore(caso.getFechaInicio())) {
            throw new IllegalArgumentException(
                    "La fecha fin no puede ser anterior a la fecha inicio");
        }

        if (caso.getDias() == null || caso.getDias() <= 0) {
            throw new IllegalArgumentException(
                    "Los días deben ser mayores que cero");
        }

        if (caso.getCanalRecepcion() == null ||
                caso.getCanalRecepcion().isBlank()) {
            throw new IllegalArgumentException(
                    "El canal de recepción es obligatorio");
        }

        if (caso.getEstado() == null || caso.getEstado().isBlank()) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }

        if (caso.getCodigoTipoNovedad() == null ||
                caso.getCodigoTipoNovedad().isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de novedad es obligatorio");
        }
    }
}
