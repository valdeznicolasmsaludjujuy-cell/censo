package com.censoms.web;

import com.censoms.domain.TipoAdicional;
import com.censoms.dto.TipoAdicionalRequest;
import com.censoms.service.TipoAdicionalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tipos-adicionales")
public class TipoAdicionalController {

    private final TipoAdicionalService service;

    public TipoAdicionalController(TipoAdicionalService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public List<TipoAdicional> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public TipoAdicional buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<TipoAdicional> crear(@Valid @RequestBody TipoAdicionalRequest request) {
        TipoAdicional creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/tipos-adicionales/" + creado.getIdTipoAdicional()))
                .body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public TipoAdicional actualizar(
            @PathVariable Long id,
            @Valid @RequestBody TipoAdicionalRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
