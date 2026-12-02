package com.censoms.service;

import com.censoms.domain.Direccion;
import com.censoms.dto.DireccionRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.DireccionRepository;
import com.censoms.repository.SecretariaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DireccionService {
    private final DireccionRepository repository;
    private final SecretariaRepository secretariaRepository;

    public DireccionService(DireccionRepository repository, SecretariaRepository secretariaRepository) {
        this.repository = repository;
        this.secretariaRepository = secretariaRepository;
    }

    public List<Direccion> listar() { return repository.findAll(); }
    public List<Direccion> listarPorSecretaria(Long idSecretaria) { return repository.findBySecretaria_IdSecretaria(idSecretaria); }
    public Direccion buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe dirección con id " + id)); }

    @Transactional
    public Direccion crear(DireccionRequest request) { Direccion e = new Direccion(); apply(e, request); return repository.save(e); }

    @Transactional
    public Direccion actualizar(Long id, DireccionRequest request) { Direccion e = buscarPorId(id); apply(e, request); return repository.save(e); }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }

    private void apply(Direccion e, DireccionRequest request) {
        e.setSecretaria(secretariaRepository.findById(request.getIdSecretaria()).orElseThrow(() -> new ResourceNotFoundException("No existe secretaría con id " + request.getIdSecretaria())));
        e.setNombre(request.getNombre());
        e.setEstado(request.isEstado());
    }
}
