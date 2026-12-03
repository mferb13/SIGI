
package com.intek.sigi.services.incapacidad;

import com.intek.sigi.entities.Caso;
import com.intek.sigi.entities.Colaborador;
import com.intek.sigi.entities.Incapacidad;
import com.intek.sigi.repositories.CasoRepository;
import com.intek.sigi.repositories.ColaboradorRepository;
import com.intek.sigi.repositories.TipoNovedadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class RegistroIncapacidadService {

    private final CasoRepository casoRepository;
    private final ColaboradorRepository colaboradorRepository;
    private final TipoNovedadRepository tipoNovedadRepository;
    private final IncapacidadService incapacidadService;

    public RegistroIncapacidadService(
            CasoRepository casoRepository,
            ColaboradorRepository colaboradorRepository,
            TipoNovedadRepository tipoNovedadRepository,
            IncapacidadService incapacidadService) {

        this.casoRepository = casoRepository;
        this.colaboradorRepository = colaboradorRepository;
        this.tipoNovedadRepository = tipoNovedadRepository;
        this.incapacidadService = incapacidadService;
    }

    @Transactional
    public Incapacidad registrar(
            String documento,
            String consecutivo,
            String codigoTipoNovedad,
            LocalDate fechaExpedicion,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Integer dias,
            String origen,
            boolean esProrroga) {

        Colaborador colaborador = colaboradorRepository
                .findByDocumento(documento)
                .orElseThrow(() ->
                        new RuntimeException("Colaborador no encontrado"));

        if (!tipoNovedadRepository.existsById(codigoTipoNovedad)) {
            throw new RuntimeException("Tipo de novedad no encontrado");
        }

        Caso caso = new Caso();
        caso.setConsecutivo(consecutivo);
        caso.setFechaRecepcion(fechaExpedicion);
        caso.setFechaRegistro(LocalDate.now());
        caso.setCanalRecepcion("PRESENCIAL");
        caso.setFechaInicio(fechaInicio);
        caso.setFechaFin(fechaFin);
        caso.setDias(dias);
        caso.setEstado("RADICADO");
        caso.setRegistroTardio(false);
        caso.setCodigoTipoNovedad(codigoTipoNovedad);
        caso.setColaborador(colaborador);

        Caso casoGuardado = casoRepository.save(caso);

        Incapacidad incapacidad = new Incapacidad();
        incapacidad.setCaso(casoGuardado);
        incapacidad.setOrigen(origen);
        incapacidad.setEsProrroga(esProrroga);

        return incapacidadService.registrar(incapacidad);
    }
}
