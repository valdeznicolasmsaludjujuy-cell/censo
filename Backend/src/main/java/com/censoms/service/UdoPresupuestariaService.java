package com.censoms.service;

import com.censoms.domain.UdoPresupuestaria;
import com.censoms.dto.UdoRequest;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.UdoPresupuestariaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UdoPresupuestariaService {
    private final UdoPresupuestariaRepository repository;
    private final UdoScopeService udoScopeService;

    public UdoPresupuestariaService(
            UdoPresupuestariaRepository repository,
            UdoScopeService udoScopeService) {
        this.repository = repository;
        this.udoScopeService = udoScopeService;
    }

    public List<UdoPresupuestaria> listar() {
        UdoScopeService.Scope scope = udoScopeService.currentScope();
        if (scope.all()) return repository.findAll();
        if (scope.idUdo() == null) return List.of();
        return repository.findById(scope.idUdo()).map(List::of).orElseGet(List::of);
    }

    public List<UdoPresupuestaria> listarDestinosTraslado() {
        return repository.findByEstadoTrueOrderByCodigoAsc();
    }

    public UdoPresupuestaria buscarPorId(Long id) {
        udoScopeService.requireUdo(id);
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe UDO con id " + id));
    }

    @Transactional
    public UdoPresupuestaria crear(UdoRequest request) {
        if (repository.existsByCodigo(request.getCodigo())) {
            throw new DuplicateResourceException("Ya existe una UDO con código " + request.getCodigo());
        }
        UdoPresupuestaria e = new UdoPresupuestaria();
        e.setCodigo(request.getCodigo());
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public UdoPresupuestaria actualizar(Long id, UdoRequest request) {
        UdoPresupuestaria e = buscarPorId(id);
        if (!e.getCodigo().equals(request.getCodigo()) && repository.existsByCodigo(request.getCodigo())) {
            throw new DuplicateResourceException("Ya existe una UDO con código " + request.getCodigo());
        }
        e.setCodigo(request.getCodigo());
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }
}
