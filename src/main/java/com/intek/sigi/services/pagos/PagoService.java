
package com.intek.sigi.services.pagos;

import com.intek.sigi.entities.Pago;
import com.intek.sigi.repositories.PagoRepository;
import com.intek.sigi.repositories.CasoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PagoService {

    private final PagoRepository pagoRepository;
    private final CasoRepository casoRepository;

    public PagoService(
            PagoRepository pagoRepository,
            CasoRepository casoRepository) {
        this.pagoRepository = pagoRepository;
        this.casoRepository = casoRepository;
    }

    public Pago registrar(Pago pago) {
        validarPago(pago);
        return pagoRepository.save(pago);
    }

    @Transactional(readOnly = true)
    public List<Pago> listar() {
        return pagoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Pago buscar(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID del pago no es válido");
        }

        return pagoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró el pago con ID: " + id));
    }

    public Pago actualizar(Long id, Pago datos) {
        validarPago(datos);

        Pago pago = buscar(id);

        pago.setIdCaso(datos.getIdCaso());
        pago.setFechaPago(datos.getFechaPago());
        pago.setDiasPagados(datos.getDiasPagados());
        pago.setValor(datos.getValor());
        pago.setSoporte(datos.getSoporte());
        pago.setIdentificado(datos.isIdentificado());

        return pagoRepository.save(pago);
    }

    public void eliminar(Long id) {
        Pago pago = buscar(id);
        pagoRepository.delete(pago);
    }

    private void validarPago(Pago pago) {

        if (pago == null) {
            throw new IllegalArgumentException(
                    "Los datos del pago son obligatorios");
        }

        if (pago.getIdCaso() == null || pago.getIdCaso() <= 0) {
            throw new IllegalArgumentException(
                    "El ID del caso es obligatorio");
        }

        if (!casoRepository.existsById(pago.getIdCaso())) {
            throw new IllegalArgumentException(
                    "El caso seleccionado no existe");
        }

        if (pago.getFechaPago() == null) {
            throw new IllegalArgumentException(
                    "La fecha del pago es obligatoria");
        }

        if (pago.getDiasPagados() == null || pago.getDiasPagados() <= 0) {
            throw new IllegalArgumentException(
                    "Los días pagados deben ser mayores que cero");
        }

        if (pago.getValor() == null || pago.getValor().signum() <= 0) {
            throw new IllegalArgumentException(
                    "El valor del pago debe ser mayor que cero");
        }
    }
}
