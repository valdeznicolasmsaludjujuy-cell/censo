package com.censoms.repository;

import com.censoms.domain.Sector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectorRepository extends JpaRepository<Sector, Long> {
    java.util.List<com.censoms.domain.Sector> findByUnidad_IdUnidad(Long idUnidad);
}
