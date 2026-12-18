package com.censoms.repository;

import com.censoms.domain.TipoAdicional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoAdicionalRepository extends JpaRepository<TipoAdicional, Long> {
    boolean existsByDescripcionIgnoreCaseAndAdicional_IdAdicional(String descripcion, Long idAdicional);
    boolean existsByAdicional_IdAdicional(Long idAdicional);
    List<TipoAdicional> findByAdicional_IdAdicionalAndEstadoTrueOrderByDescripcionAsc(Long idAdicional);
}
