package com.censoms.service;

import com.censoms.domain.Sector;
import com.censoms.dto.SectorRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.SectorRepository;
import com.censoms.repository.UnidadOrganizativaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SectorService {
    private final SectorRepository repository;
    private final UnidadOrganizativaRepository unidadRepository;

    public SectorService(SectorRepository repository, UnidadOrganizativaRepository unidadRepository) {
        this.repository = repository;
        this.unidadRepository = unidadRepository;
    }

    public List<Sector> listar() { return repository.findAll(); }
    public List<Sector> listarPorUnidad(Long idUnidad) { return repository.findByUnidad_IdUnidad(idUnidad); }
    public Sector buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe sector con id " + id)); }

    @Transactional
    public Sector crear(SectorRequest request) { Sector e = new Sector(); apply(e, request); return repository.save(e); }
    @Transactional
    public Sector actualizar(Long id, SectorRequest request) { Sector e = buscarPorId(id); apply(e, request); return repository.save(e); }
    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }

    private void apply(Sector e, SectorRequest request) {
        e.setUnidad(unidadRepository.findById(request.getIdUnidad()).orElseThrow(() -> new ResourceNotFoundException("No existe unidad con id " + request.getIdUnidad())));
        e.setNombre(request.getNombre());
        e.setEstado(request.isEstado());
    }
}
