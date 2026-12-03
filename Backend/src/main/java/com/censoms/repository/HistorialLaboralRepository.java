package com.censoms.repository;

import com.censoms.domain.HistorialLaboral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistorialLaboralRepository extends JpaRepository<HistorialLaboral, Long> {
    void deleteByLegajo_Persona_IdPersona(Long idPersona);
}
