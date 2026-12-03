
package com.intek.sigi.repositories;

import com.intek.sigi.entities.Caso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CasoRepository extends JpaRepository<Caso, Long> {

    @Query("""
        SELECT c FROM Caso c
        JOIN c.colaborador col
        WHERE (:consecutivo IS NULL OR
               LOWER(c.consecutivo) LIKE LOWER(CONCAT('%', :consecutivo, '%')))
        AND (:colaborador IS NULL OR
             LOWER(col.nombreCompleto) LIKE LOWER(CONCAT('%', :colaborador, '%'))
             OR col.documento LIKE CONCAT('%', :colaborador, '%'))
        AND (:tipo IS NULL OR
             LOWER(c.codigoTipoNovedad) LIKE LOWER(CONCAT('%', :tipo, '%')))
        AND (:estado IS NULL OR
             LOWER(c.estado) = LOWER(:estado))
        AND (:fechaInicio IS NULL OR c.fechaInicio >= :fechaInicio)
        AND (:fechaFin IS NULL OR c.fechaFin <= :fechaFin)
        """)
    List<Caso> filtrarCasos(
            @Param("consecutivo") String consecutivo,
            @Param("colaborador") String colaborador,
            @Param("tipo") String tipo,
            @Param("estado") String estado,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );

    // Método utilizado por CasoService
    List<Caso> findByConsecutivoContainingIgnoreCase(String consecutivo);
}
