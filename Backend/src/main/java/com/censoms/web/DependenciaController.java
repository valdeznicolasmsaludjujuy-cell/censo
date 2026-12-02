package com.censoms.web;

import com.censoms.domain.Dependencia;
import com.censoms.dto.DependenciaRequest;
import com.censoms.service.DependenciaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/dependencias")
public class DependenciaController {
    private final DependenciaService service;
    public DependenciaController(DependenciaService service) { this.service = service; }

    @GetMapping @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public List<Dependencia> listar() { return service.listar(); }
    @GetMapping("/{id}") @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public Dependencia buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Dependencia> crear(@Valid @RequestBody DependenciaRequest request) {
        Dependencia creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/dependencias/" + creado.getIdDependencia())).body(creado);
    }
    @PutMapping("/{id}") @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public Dependencia actualizar(@PathVariable Long id, @Valid @RequestBody DependenciaRequest request) { return service.actualizar(id, request); }
    @DeleteMapping("/{id}") @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
