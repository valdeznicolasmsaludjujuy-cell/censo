package com.censoms.repository;

import com.censoms.domain.Agrupamiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgrupamientoRepository extends JpaRepository<Agrupamiento, Long> {
    boolean existsByDescripcion(String descripcion);
}
