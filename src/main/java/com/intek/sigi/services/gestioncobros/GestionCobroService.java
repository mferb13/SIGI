
package com.intek.sigi.services.gestioncobros;

import com.intek.sigi.entities.GestionCobro;
import com.intek.sigi.repositories.CasoRepository;
import com.intek.sigi.repositories.GestionCobroRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GestionCobroService {

    private final GestionCobroRepository gestionCobroRepository;
    private final CasoRepository casoRepository;

    public GestionCobroService(
            GestionCobroRepository gestionCobroRepository,
            CasoRepository casoRepository) {
        this.gestionCobroRepository = gestionCobroRepository;
        this.casoRepository = casoRepository;
    }

    // Registrar una gestión de cobro
    public GestionCobro registrar(GestionCobro gestionCobro) {
        validar(gestionCobro);
        return gestionCobroRepository.save(gestionCobro);
    }

    // Listar todas las gestiones
    @Transactional(readOnly = true)
    public List<GestionCobro> listar() {
        return gestionCobroRepository.findAll();
    }

    // Buscar una gestión por su ID
    @Transactional(readOnly = true)
    public GestionCobro buscar(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID de la gestión no es válido.");
        }

        return gestionCobroRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("No se encontró la gestión de cobro: " + id));
    }

    // Actualizar una gestión
    public GestionCobro actualizar(Long id, GestionCobro datos) {
        validar(datos);

        GestionCobro gestion = buscar(id);

        gestion.setIdCaso(datos.getIdCaso());
        gestion.setFecha(datos.getFecha());
        gestion.setTipo(datos.getTipo());
        gestion.setMedio(datos.getMedio());
        gestion.setFundamento(datos.getFundamento());
        gestion.setRespuesta(datos.getRespuesta());
        gestion.setFechaCompromiso(datos.getFechaCompromiso());

        return gestionCobroRepository.save(gestion);
    }

    // Eliminar una gestión
    public void eliminar(Long id) {
        GestionCobro gestion = buscar(id);
        gestionCobroRepository.delete(gestion);
    }

    // Validar los datos antes de guardar
    private void validar(GestionCobro gestion) {
        if (gestion == null) {
            throw new IllegalArgumentException("Los datos de la gestión son obligatorios.");
        }

        if (gestion.getIdCaso() == null) {
            throw new IllegalArgumentException("Debe seleccionar un caso.");
        }

        if (!casoRepository.existsById(gestion.getIdCaso())) {
            throw new IllegalArgumentException("El caso seleccionado no existe.");
        }

        if (gestion.getFecha() == null) {
            throw new IllegalArgumentException("La fecha de gestión es obligatoria.");
        }

        if (gestion.getTipo() == null || gestion.getTipo().isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de gestión.");
        }

        if (gestion.getTipo().length() > 50) {
            throw new IllegalArgumentException("El tipo de gestión no puede superar 50 caracteres.");
        }

        if (gestion.getMedio() != null && gestion.getMedio().length() > 50) {
            throw new IllegalArgumentException("El medio no puede superar 50 caracteres.");
        }
    }
}
