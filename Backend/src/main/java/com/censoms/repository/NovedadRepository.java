package com.censoms.repository;

import com.censoms.domain.Novedad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NovedadRepository extends JpaRepository<Novedad, Long> {
    java.util.List<Novedad> findByLegajo_Persona_IdPersonaOrderByFechaDesdeAscIdNovedadAsc(Long idPersona);

    void deleteByLegajo_Persona_IdPersona(Long idPersona);
}
