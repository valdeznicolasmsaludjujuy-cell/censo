package com.censoms.repository;

import com.censoms.domain.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    Optional<Persona> findByDni(String dni);

    boolean existsByDni(String dni);

    @Query("""
            select p from Persona p
            where exists (
                select l.idLegajo from Legajo l
                where l.persona = p
                  and l.idLegajo = (
                      select max(actual.idLegajo) from Legajo actual where actual.persona = p
                  )
                  and l.udo.idUdo = :idUdo
            )
            """)
    List<Persona> findAllByLatestLegajoUdoId(@Param("idUdo") Long idUdo);
}
