package com.censoms.repository;

import com.censoms.domain.Funcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FuncionRepository extends JpaRepository<Funcion, Long> {
    boolean existsByDescripcion(String descripcion);
}
