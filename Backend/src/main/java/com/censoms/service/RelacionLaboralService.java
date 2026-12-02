package com.censoms.service;

import com.censoms.domain.RelacionLaboral;
import com.censoms.dto.CatalogoRequest;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.RelacionLaboralRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RelacionLaboralService {
    private final RelacionLaboralRepository repository;
    public RelacionLaboralService(RelacionLaboralRepository repository) { this.repository = repository; }

    public List<RelacionLaboral> listar() { return repository.findAll(); }
    public RelacionLaboral buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe relacionlaboral con id " + id)); }

    @Transactional
    public RelacionLaboral crear(CatalogoRequest request) {
        if (repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe relacionlaboral con descripción " + request.getDescripcion());
        RelacionLaboral e = new RelacionLaboral();
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public RelacionLaboral actualizar(Long id, CatalogoRequest request) {
        RelacionLaboral e = buscarPorId(id);
        if (!e.getDescripcion().equals(request.getDescripcion()) && repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe relacionlaboral con descripción " + request.getDescripcion());
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }
}
