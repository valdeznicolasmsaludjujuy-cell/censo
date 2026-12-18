package com.censoms.service;

import com.censoms.domain.Adicional;
import com.censoms.domain.TipoAdicional;
import com.censoms.dto.TipoAdicionalRequest;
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
public class TipoAdicionalService {

    private final TipoAdicionalRepository repository;
    private final AdicionalRepository adicionalRepository;
    private final LegajoAdicionalRepository asignacionRepository;

    public TipoAdicionalService(
            TipoAdicionalRepository repository,
            AdicionalRepository adicionalRepository,
            LegajoAdicionalRepository asignacionRepository) {
        this.repository = repository;
        this.adicionalRepository = adicionalRepository;
        this.asignacionRepository = asignacionRepository;
    }

    public List<TipoAdicional> listar() {
        return repository.findAll();
    }

    public TipoAdicional buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe tipo de adicional con id " + id));
    }

    @Transactional
    public TipoAdicional crear(TipoAdicionalRequest request) {
        Adicional adicional = buscarAdicional(request.getIdAdicional());
        validarDuplicado(request, adicional, null);
        TipoAdicional tipo = new TipoAdicional();
        tipo.setAdicional(adicional);
        tipo.setDescripcion(request.getDescripcion().trim());
        tipo.setEstado(request.isEstado());
        return repository.save(tipo);
    }

    @Transactional
    public TipoAdicional actualizar(Long id, TipoAdicionalRequest request) {
        TipoAdicional tipo = buscarPorId(id);
        Adicional adicional = buscarAdicional(request.getIdAdicional());
        validarDuplicado(request, adicional, id);
        tipo.setAdicional(adicional);
        tipo.setDescripcion(request.getDescripcion().trim());
        tipo.setEstado(request.isEstado());
        return repository.save(tipo);
    }

    @Transactional
    public void eliminar(Long id) {
        TipoAdicional tipo = buscarPorId(id);
        if (asignacionRepository.existsByTipoAdicional_IdTipoAdicional(id)) {
            throw new DuplicateResourceException(
                    "No se puede eliminar el tipo porque está asignado a personas; desactivalo para conservar los datos");
        }
        repository.delete(tipo);
    }

    private Adicional buscarAdicional(Long id) {
        return adicionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe adicional con id " + id));
    }

    private void validarDuplicado(TipoAdicionalRequest request, Adicional adicional, Long idIgnorado) {
        boolean existe = repository.existsByDescripcionIgnoreCaseAndAdicional_IdAdicional(
                request.getDescripcion().trim(), adicional.getIdAdicional());
        if (existe && (idIgnorado == null || !buscarPorId(idIgnorado).getDescripcion()
                .equalsIgnoreCase(request.getDescripcion().trim()))) {
            throw new DuplicateResourceException(
                    "Ya existe ese tipo en el adicional " + adicional.getDescripcion());
        }
    }
}
