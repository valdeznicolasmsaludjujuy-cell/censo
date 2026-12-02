package com.censoms.service;

import com.censoms.domain.Categoria;
import com.censoms.dto.CategoriaRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.CategoriaRepository;
import com.censoms.repository.EscalafonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoriaService {
    private final CategoriaRepository repository;
    private final EscalafonRepository escalafonRepository;

    public CategoriaService(CategoriaRepository repository, EscalafonRepository escalafonRepository) {
        this.repository = repository;
        this.escalafonRepository = escalafonRepository;
    }

    public List<Categoria> listar() { return repository.findAll(); }
    public Categoria buscarPorId(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe categoría con id " + id)); }

    @Transactional
    public Categoria crear(CategoriaRequest request) { Categoria e = new Categoria(); apply(e, request); return repository.save(e); }
    @Transactional
    public Categoria actualizar(Long id, CategoriaRequest request) { Categoria e = buscarPorId(id); apply(e, request); return repository.save(e); }
    @Transactional
    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }

    private void apply(Categoria e, CategoriaRequest request) {
        e.setEscalafon(escalafonRepository.findById(request.getIdEscalafon()).orElseThrow(() -> new ResourceNotFoundException("No existe escalafón con id " + request.getIdEscalafon())));
        e.setDescripcion(request.getDescripcion());
        e.setEstado(request.isEstado());
    }
}
