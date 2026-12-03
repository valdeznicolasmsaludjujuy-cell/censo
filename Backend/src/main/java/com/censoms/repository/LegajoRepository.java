package com.censoms.repository;

import com.censoms.domain.Legajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LegajoRepository extends JpaRepository<Legajo, Long> {
    Optional<Legajo> findFirstByPersona_IdPersonaOrderByIdLegajoDesc(Long idPersona);
    @Query("""
            select l from Legajo l
            where l.idLegajo = (
                select max(actual.idLegajo) from Legajo actual where actual.persona = l.persona
            )
              and l.udo.idUdo = :idUdo
            """)
    List<Legajo> findLatestByUdoId(@Param("idUdo") Long idUdo);
    void deleteByPersona_IdPersona(Long idPersona);
}
