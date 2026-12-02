package com.censoms.repository;

import com.censoms.domain.Secretaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SecretariaRepository extends JpaRepository<Secretaria, Long> {
    java.util.List<com.censoms.domain.Secretaria> findByUdo_IdUdo(Long idUdo);
}
