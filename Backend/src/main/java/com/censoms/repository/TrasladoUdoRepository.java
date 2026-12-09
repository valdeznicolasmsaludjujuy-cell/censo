package com.censoms.repository;

import com.censoms.domain.TrasladoUdo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrasladoUdoRepository extends JpaRepository<TrasladoUdo, Long> {
    boolean existsByIdLegajoAndEstado(Long idLegajo, TrasladoUdo.Estado estado);

    List<TrasladoUdo> findByUdoDestino_IdUdoAndEstadoOrderBySolicitadoAtAsc(
            Long idUdo, TrasladoUdo.Estado estado);

    List<TrasladoUdo> findByEstadoOrderBySolicitadoAtAsc(TrasladoUdo.Estado estado);

    void deleteByIdPersona(Long idPersona);
}
