package com.censoms.service;

import com.censoms.domain.Escalafon;
import com.censoms.dto.CatalogoRequest;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.EscalafonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EscalafonService {
    private final EscalafonRepository repository;
    public EscalafonService(EscalafonRepository repository) { this.repository = repository; }

    public List<Escalafon> listar() { return repository.findAll(); }
    public Escalafon buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe escalafon con id " + id)); }

    @Transactional
    public Escalafon crear(CatalogoRequest request) {
        if (repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe escalafon con descripción " + request.getDescripcion());
        Escalafon e = new Escalafon();
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public Escalafon actualizar(Long id, CatalogoRequest request) {
        Escalafon e = buscarPorId(id);
        if (!e.getDescripcion().equals(request.getDescripcion()) && repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe escalafon con descripción " + request.getDescripcion());
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }
}
