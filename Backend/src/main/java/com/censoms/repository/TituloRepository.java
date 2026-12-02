package com.censoms.repository;

import com.censoms.domain.Titulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TituloRepository extends JpaRepository<Titulo, Long> {
    boolean existsByDescripcion(String descripcion);
}
