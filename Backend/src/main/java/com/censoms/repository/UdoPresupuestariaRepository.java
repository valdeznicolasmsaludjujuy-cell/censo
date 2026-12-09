package com.censoms.repository;

import com.censoms.domain.UdoPresupuestaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UdoPresupuestariaRepository extends JpaRepository<UdoPresupuestaria, Long> {
    boolean existsByCodigo(String codigo);

    java.util.List<UdoPresupuestaria> findByEstadoTrueOrderByCodigoAsc();
}
