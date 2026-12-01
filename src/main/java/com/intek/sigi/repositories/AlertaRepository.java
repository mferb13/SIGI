
package com.intek.sigi.repositories;

import com.intek.sigi.entities.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByIdCaso(Long idCaso);

    List<Alerta> findByAtendidaFalse();

    boolean existsByIdCasoAndTipoAndAtendidaFalse(
            Long idCaso,
            String tipo
    );
}
