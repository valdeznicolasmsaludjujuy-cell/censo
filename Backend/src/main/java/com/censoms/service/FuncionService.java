package com.censoms.service;

import com.censoms.domain.Funcion;
import com.censoms.dto.CatalogoRequest;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.FuncionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FuncionService {
    private final FuncionRepository repository;
    public FuncionService(FuncionRepository repository) { this.repository = repository; }

    public List<Funcion> listar() { return repository.findAll(); }
    public Funcion buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe funcion con id " + id)); }

    @Transactional
    public Funcion crear(CatalogoRequest request) {
        if (repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe funcion con descripción " + request.getDescripcion());
        Funcion e = new Funcion();
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public Funcion actualizar(Long id, CatalogoRequest request) {
        Funcion e = buscarPorId(id);
        if (!e.getDescripcion().equals(request.getDescripcion()) && repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe funcion con descripción " + request.getDescripcion());
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }
}
