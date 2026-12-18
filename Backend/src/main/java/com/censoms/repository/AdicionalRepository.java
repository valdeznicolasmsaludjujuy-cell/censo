package com.censoms.repository;

import com.censoms.domain.Adicional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdicionalRepository extends JpaRepository<Adicional, Long> {
    boolean existsByDescripcionIgnoreCase(String descripcion);
}
