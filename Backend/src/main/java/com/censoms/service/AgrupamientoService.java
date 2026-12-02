package com.censoms.service;

import com.censoms.domain.Agrupamiento;
import com.censoms.dto.CatalogoRequest;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.AgrupamientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AgrupamientoService {
    private final AgrupamientoRepository repository;
    public AgrupamientoService(AgrupamientoRepository repository) { this.repository = repository; }

    public List<Agrupamiento> listar() { return repository.findAll(); }
    public Agrupamiento buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe agrupamiento con id " + id)); }

    @Transactional
    public Agrupamiento crear(CatalogoRequest request) {
        if (repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe agrupamiento con descripción " + request.getDescripcion());
        Agrupamiento e = new Agrupamiento();
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public Agrupamiento actualizar(Long id, CatalogoRequest request) {
        Agrupamiento e = buscarPorId(id);
        if (!e.getDescripcion().equals(request.getDescripcion()) && repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe agrupamiento con descripción " + request.getDescripcion());
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }
}
