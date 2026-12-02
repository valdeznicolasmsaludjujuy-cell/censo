package com.censoms.service;

import com.censoms.domain.Dependencia;
import com.censoms.dto.DependenciaRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.DependenciaRepository;
import com.censoms.repository.UdoPresupuestariaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DependenciaService {
    private final DependenciaRepository repository;
    private final UdoPresupuestariaRepository udoRepository;

    public DependenciaService(DependenciaRepository repository, UdoPresupuestariaRepository udoRepository) {
        this.repository = repository;
        this.udoRepository = udoRepository;
    }

    public List<Dependencia> listar() { return repository.findAll(); }
    public Dependencia buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe dependencia con id " + id)); }

    @Transactional
    public Dependencia crear(DependenciaRequest request) { Dependencia e = new Dependencia(); apply(e, request); return repository.save(e); }
    @Transactional
    public Dependencia actualizar(Long id, DependenciaRequest request) { Dependencia e = buscarPorId(id); apply(e, request); return repository.save(e); }
    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }

    private void apply(Dependencia e, DependenciaRequest request) {
        e.setCodigo(request.getCodigo());
        e.setDescripcion(request.getDescripcion());
        e.setUdo(udoRepository.findById(request.getIdUdo()).orElseThrow(() -> new ResourceNotFoundException("No existe UDO con id " + request.getIdUdo())));
        e.setEstado(request.isEstado());
    }
}
