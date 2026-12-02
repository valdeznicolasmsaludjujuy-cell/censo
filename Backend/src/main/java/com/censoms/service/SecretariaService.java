package com.censoms.service;

import com.censoms.domain.Secretaria;
import com.censoms.dto.SecretariaRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.SecretariaRepository;
import com.censoms.repository.UdoPresupuestariaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SecretariaService {
    private final SecretariaRepository repository;
    private final UdoPresupuestariaRepository udoRepository;

    public SecretariaService(SecretariaRepository repository, UdoPresupuestariaRepository udoRepository) {
        this.repository = repository;
        this.udoRepository = udoRepository;
    }

    public List<Secretaria> listar() { return repository.findAll(); }
    public List<Secretaria> listarPorUdo(Long idUdo) { return repository.findByUdo_IdUdo(idUdo); }
    public Secretaria buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe secretaría con id " + id)); }

    @Transactional
    public Secretaria crear(SecretariaRequest request) {
        Secretaria e = new Secretaria();
        apply(e, request);
        return repository.save(e);
    }

    @Transactional
    public Secretaria actualizar(Long id, SecretariaRequest request) {
        Secretaria e = buscarPorId(id);
        apply(e, request);
        return repository.save(e);
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }

    private void apply(Secretaria e, SecretariaRequest request) {
        e.setUdo(udoRepository.findById(request.getIdUdo()).orElseThrow(() -> new ResourceNotFoundException("No existe UDO con id " + request.getIdUdo())));
        e.setNombre(request.getNombre());
        e.setEstado(request.isEstado());
    }
}
