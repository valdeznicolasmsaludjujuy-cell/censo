package com.censoms.repository;

import com.censoms.domain.Legajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LegajoRepository extends JpaRepository<Legajo, Long> {
    Optional<Legajo> findFirstByPersona_IdPersonaOrderByIdLegajoDesc(Long idPersona);
    void deleteByPersona_IdPersona(Long idPersona);
}
