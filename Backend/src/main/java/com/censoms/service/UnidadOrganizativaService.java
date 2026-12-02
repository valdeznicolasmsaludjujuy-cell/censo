package com.censoms.service;

import com.censoms.domain.TipoUnidad;
import com.censoms.domain.UnidadOrganizativa;
import com.censoms.dto.UnidadOrganizativaRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.DireccionRepository;
import com.censoms.repository.UnidadOrganizativaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UnidadOrganizativaService {
    private final UnidadOrganizativaRepository repository;
    private final DireccionRepository direccionRepository;

    public UnidadOrganizativaService(UnidadOrganizativaRepository repository, DireccionRepository direccionRepository) {
        this.repository = repository;
        this.direccionRepository = direccionRepository;
    }

    public List<UnidadOrganizativa> listar() { return repository.findAll(); }
    public List<UnidadOrganizativa> listarPorDireccion(Long idDireccion) { return repository.findByDireccion_IdDireccion(idDireccion); }
    public UnidadOrganizativa buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe unidad con id " + id)); }

    @Transactional
    public UnidadOrganizativa crear(UnidadOrganizativaRequest request) { UnidadOrganizativa e = new UnidadOrganizativa(); apply(e, request); return repository.save(e); }
    @Transactional
    public UnidadOrganizativa actualizar(Long id, UnidadOrganizativaRequest request) { UnidadOrganizativa e = buscarPorId(id); apply(e, request); return repository.save(e); }
    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }

    private void apply(UnidadOrganizativa e, UnidadOrganizativaRequest request) {
        e.setDireccion(direccionRepository.findById(request.getIdDireccion()).orElseThrow(() -> new ResourceNotFoundException("No existe dirección con id " + request.getIdDireccion())));
        e.setNombre(request.getNombre());
        e.setTipo(TipoUnidad.desdeValor(request.getTipo()));
        e.setEstado(request.isEstado());
    }
}
