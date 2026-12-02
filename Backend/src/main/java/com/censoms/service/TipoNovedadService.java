package com.censoms.service;

import com.censoms.domain.TipoNovedad;
import com.censoms.dto.CatalogoRequest;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.TipoNovedadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TipoNovedadService {
    private final TipoNovedadRepository repository;
    public TipoNovedadService(TipoNovedadRepository repository) { this.repository = repository; }

    public List<TipoNovedad> listar() { return repository.findAll(); }
    public TipoNovedad buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe tiponovedad con id " + id)); }

    @Transactional
    public TipoNovedad crear(CatalogoRequest request) {
        if (repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe tiponovedad con descripción " + request.getDescripcion());
        TipoNovedad e = new TipoNovedad();
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public TipoNovedad actualizar(Long id, CatalogoRequest request) {
        TipoNovedad e = buscarPorId(id);
        if (!e.getDescripcion().equals(request.getDescripcion()) && repository.existsByDescripcion(request.getDescripcion()))
            throw new DuplicateResourceException("Ya existe tiponovedad con descripción " + request.getDescripcion());
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
        return repository.save(e);
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }
}
