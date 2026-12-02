package com.censoms.repository;

import com.censoms.domain.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DireccionRepository extends JpaRepository<Direccion, Long> {
    java.util.List<com.censoms.domain.Direccion> findBySecretaria_IdSecretaria(Long idSecretaria);
}
