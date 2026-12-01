
package com.intek.sigi.repositories;

import com.intek.sigi.entities.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistorialEstadoRepository
        extends JpaRepository<HistorialEstado, Long> {

    List<HistorialEstado> findByIdCasoOrderByFechaCambioDesc(Long idCaso);
}
