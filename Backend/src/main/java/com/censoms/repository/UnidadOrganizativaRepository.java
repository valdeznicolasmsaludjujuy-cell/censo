package com.censoms.repository;

import com.censoms.domain.UnidadOrganizativa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UnidadOrganizativaRepository extends JpaRepository<UnidadOrganizativa, Long> {
    java.util.List<com.censoms.domain.UnidadOrganizativa> findByDireccion_IdDireccion(Long idDireccion);
}
