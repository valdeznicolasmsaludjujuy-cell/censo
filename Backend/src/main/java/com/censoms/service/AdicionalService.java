package com.censoms.service;

import com.censoms.domain.Adicional;
import com.censoms.dto.CatalogoRequest;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.AdicionalRepository;
import com.censoms.repository.LegajoAdicionalRepository;
import com.censoms.repository.TipoAdicionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdicionalService {

    private final AdicionalRepository repository;
    private final TipoAdicionalRepository tipoRepository;
    private final LegajoAdicionalRepository asignacionRepository;

    public AdicionalService(
            AdicionalRepository repository,
            TipoAdicionalRepository tipoRepository,
            LegajoAdicionalRepository asignacionRepository) {
        this.repository = repository;
        this.tipoRepository = tipoRepository;
        this.asignacionRepository = asignacionRepository;
    }

    public List<Adicional> listar() {
        return repository.findAll();
    }

    public Adicional buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe adicional con id " + id));
    }

    @Transactional
    public Adicional crear(CatalogoRequest request) {
        validarDescripcionDuplicada(request.getDescripcion(), null);
        Adicional adicional = new Adicional();
        adicional.setDescripcion(request.getDescripcion().trim());
        adicional.setEstado(request.isEstado());
        return repository.save(adicional);
    }

    @Transactional
    public Adicional actualizar(Long id, CatalogoRequest request) {
        Adicional adicional = buscarPorId(id);
        validarDescripcionDuplicada(request.getDescripcion(), id);
        adicional.setDescripcion(request.getDescripcion().trim());
        adicional.setEstado(request.isEstado());
        return repository.save(adicional);
    }

    @Transactional
    public void eliminar(Long id) {
        Adicional adicional = buscarPorId(id);
        if (tipoRepository.existsByAdicional_IdAdicional(id)
                || asignacionRepository.existsByAdicional_IdAdicional(id)) {
            throw new DuplicateResourceException(
                    "No se puede eliminar el adicional porque tiene tipos o asignaciones; desactivalo para conservar los datos");
        }
        repository.delete(adicional);
    }

    private void validarDescripcionDuplicada(String descripcion, Long idIgnorado) {
        if (repository.existsByDescripcionIgnoreCase(descripcion.trim())
                && (idIgnorado == null || !buscarPorId(idIgnorado).getDescripcion().equalsIgnoreCase(descripcion.trim()))) {
            throw new DuplicateResourceException("Ya existe un adicional con descripción " + descripcion.trim());
        }
    }
}
