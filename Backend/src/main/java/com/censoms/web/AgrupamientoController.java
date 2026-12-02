package com.censoms.web;

import com.censoms.domain.Agrupamiento;
import com.censoms.dto.CatalogoRequest;
import com.censoms.service.AgrupamientoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/agrupamientos")
public class AgrupamientoController {
    private final AgrupamientoService service;
    public AgrupamientoController(AgrupamientoService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','AGRUPAMIENTO_READ','AGRUPAMIENTO_WRITE','ROLES_READ')")
    public List<Agrupamiento> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','AGRUPAMIENTO_READ','AGRUPAMIENTO_WRITE','ROLES_READ')")
    public Agrupamiento buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('AGRUPAMIENTO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Agrupamiento> crear(@Valid @RequestBody CatalogoRequest request) {
        Agrupamiento creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/agrupamientos/" + creado.getIdAgrupamiento())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('AGRUPAMIENTO_WRITE','ROLES_WRITE')")
    public Agrupamiento actualizar(@PathVariable Long id, @Valid @RequestBody CatalogoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('AGRUPAMIENTO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
