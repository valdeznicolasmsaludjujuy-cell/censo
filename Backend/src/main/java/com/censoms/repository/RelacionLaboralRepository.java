package com.censoms.repository;

import com.censoms.domain.RelacionLaboral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RelacionLaboralRepository extends JpaRepository<RelacionLaboral, Long> {
    boolean existsByDescripcion(String descripcion);
}
