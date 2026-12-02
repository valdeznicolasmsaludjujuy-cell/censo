package com.censoms.web;

import com.censoms.domain.Titulo;
import com.censoms.dto.CatalogoRequest;
import com.censoms.service.TituloService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/titulos")
public class TituloController {
    private final TituloService service;
    public TituloController(TituloService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public List<Titulo> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public Titulo buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Titulo> crear(@Valid @RequestBody CatalogoRequest request) {
        Titulo creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/titulos/" + creado.getIdTitulo())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public Titulo actualizar(@PathVariable Long id, @Valid @RequestBody CatalogoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
