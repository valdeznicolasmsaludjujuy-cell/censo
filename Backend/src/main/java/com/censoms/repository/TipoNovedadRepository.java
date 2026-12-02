package com.censoms.repository;

import com.censoms.domain.TipoNovedad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoNovedadRepository extends JpaRepository<TipoNovedad, Long> {
    boolean existsByDescripcion(String descripcion);
}
