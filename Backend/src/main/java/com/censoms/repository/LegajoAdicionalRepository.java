package com.censoms.repository;

import com.censoms.domain.LegajoAdicional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LegajoAdicionalRepository extends JpaRepository<LegajoAdicional, Long> {
    boolean existsByAdicional_IdAdicional(Long idAdicional);
    boolean existsByTipoAdicional_IdTipoAdicional(Long idTipoAdicional);
}
