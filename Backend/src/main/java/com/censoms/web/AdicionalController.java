package com.censoms.web;

import com.censoms.domain.Adicional;
import com.censoms.dto.CatalogoRequest;
import com.censoms.service.AdicionalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/adicionales")
public class AdicionalController {

    private final AdicionalService service;

    public AdicionalController(AdicionalService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public List<Adicional> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public Adicional buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Adicional> crear(@Valid @RequestBody CatalogoRequest request) {
        Adicional creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/adicionales/" + creado.getIdAdicional())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public Adicional actualizar(@PathVariable Long id, @Valid @RequestBody CatalogoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
