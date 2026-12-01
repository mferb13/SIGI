
package com.intek.sigi.repositories;

import com.intek.sigi.entities.PlazoTranscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlazoTranscripcionRepository
        extends JpaRepository<PlazoTranscripcion, Long> {

    Optional<PlazoTranscripcion> findByIdEntidadAndCodigoTipoNovedad(
            Integer idEntidad,
            String codigoTipoNovedad
    );
}
