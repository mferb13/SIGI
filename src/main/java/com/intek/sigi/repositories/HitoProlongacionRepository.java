
package com.intek.sigi.repositories;

import com.intek.sigi.entities.HitoProlongacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HitoProlongacionRepository extends JpaRepository<HitoProlongacion, Long> {

    boolean existsByIdCasoAndDias(Long idCaso, Integer dias);
}
