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

    public UdoPresupuestariaService(UdoPresupuestariaRepository repository) { this.repository = repository; }

    public List<UdoPresupuestaria> listar() { return repository.findAll(); }

    public UdoPresupuestaria buscarPorId(Long id) {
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
