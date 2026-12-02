package com.censoms.repository;

import com.censoms.domain.Escalafon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EscalafonRepository extends JpaRepository<Escalafon, Long> {
    boolean existsByDescripcion(String descripcion);
}
