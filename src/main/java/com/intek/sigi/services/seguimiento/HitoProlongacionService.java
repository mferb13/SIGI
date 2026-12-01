
package com.intek.sigi.services.seguimiento;

import com.intek.sigi.entities.HitoProlongacion;
import com.intek.sigi.repositories.HitoProlongacionRepository;
import com.intek.sigi.services.alertas.AlertaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class HitoProlongacionService {

    private final HitoProlongacionRepository repository;
    private final AlertaService alertaService;

    private static final List<Integer> HITOS_PERMITIDOS =
            List.of(90, 120, 150, 180);

    public HitoProlongacionService(
            HitoProlongacionRepository repository,
            AlertaService alertaService) {
        this.repository = repository;
        this.alertaService = alertaService;
    }

    public HitoProlongacion registrar(HitoProlongacion hito) {
        validar(hito);
        normalizar(hito);

        if (repository.existsByIdCasoAndDias(
                hito.getIdCaso(), hito.getDias())) {
            throw new IllegalArgumentException(
                    "Este hito ya está registrado para el caso");
        }

        HitoProlongacion guardado = repository.save(hito);

        alertaService.generar(
                guardado.getIdCaso(),
                "INCAPACIDAD_PROLONGADA_" + guardado.getDias() + "_DIAS",
                1
        );

        return guardado;
    }

    @Transactional(readOnly = true)
    public List<HitoProlongacion> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public HitoProlongacion buscar(Long id) {
        validarId(id);

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Hito no encontrado: " + id));
    }

    public HitoProlongacion actualizar(Long id, HitoProlongacion datos) {
        validarId(id);
        validar(datos);
        normalizar(datos);

        HitoProlongacion hito = buscar(id);

        if (repository.existsByIdCasoAndDias(
                datos.getIdCaso(), datos.getDias())
                && (!hito.getIdCaso().equals(datos.getIdCaso())
                || !hito.getDias().equals(datos.getDias()))) {
            throw new IllegalArgumentException(
                    "Este hito ya está registrado para el caso");
        }

        hito.setIdCaso(datos.getIdCaso());
        hito.setDias(datos.getDias());
        hito.setFechaAlcanzado(datos.getFechaAlcanzado());
        hito.setFechaSolicitudConcepto(datos.getFechaSolicitudConcepto());
        hito.setFechaConcepto(datos.getFechaConcepto());
        hito.setConcepto(datos.getConcepto());
        hito.setEnviadoAfp(datos.isEnviadoAfp());
        hito.setComunicadoColaborador(datos.isComunicadoColaborador());

        return repository.save(hito);
    }

    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private void validar(HitoProlongacion hito) {
        if (hito == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }

        if (hito.getIdCaso() == null || hito.getIdCaso() <= 0) {
            throw new IllegalArgumentException("El ID del caso es obligatorio");
        }

        if (hito.getDias() == null ||
                !HITOS_PERMITIDOS.contains(hito.getDias())) {
            throw new IllegalArgumentException(
                    "Los días deben ser 90, 120, 150 o 180");
        }

        if (hito.getFechaAlcanzado() == null) {
            throw new IllegalArgumentException(
                    "La fecha alcanzada es obligatoria");
        }

        if (hito.getFechaSolicitudConcepto() != null &&
                hito.getFechaSolicitudConcepto()
                        .isBefore(hito.getFechaAlcanzado())) {
            throw new IllegalArgumentException(
                    "La solicitud no puede ser anterior al hito alcanzado");
        }

        if (hito.getFechaConcepto() != null &&
                hito.getFechaSolicitudConcepto() == null) {
            throw new IllegalArgumentException(
                    "Debe registrar la fecha de solicitud del concepto");
        }

        if (hito.getFechaConcepto() != null &&
                hito.getFechaConcepto()
                        .isBefore(hito.getFechaSolicitudConcepto())) {
            throw new IllegalArgumentException(
                    "La fecha del concepto no puede ser anterior a la solicitud");
        }

        if (hito.getConcepto() != null &&
                hito.getConcepto().trim().length() > 30) {
            throw new IllegalArgumentException(
                    "El concepto no puede superar 30 caracteres");
        }
    }

    private void normalizar(HitoProlongacion hito) {
        if (hito.getConcepto() != null) {
            hito.setConcepto(hito.getConcepto().trim());
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID no es válido");
        }
    }
}
