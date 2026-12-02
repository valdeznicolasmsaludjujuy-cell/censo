package com.censoms.web;

import com.censoms.domain.RelacionLaboral;
import com.censoms.dto.CatalogoRequest;
import com.censoms.service.RelacionLaboralService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/relaciones-laborales")
public class RelacionLaboralController {
    private final RelacionLaboralService service;
    public RelacionLaboralController(RelacionLaboralService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public List<RelacionLaboral> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public RelacionLaboral buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<RelacionLaboral> crear(@Valid @RequestBody CatalogoRequest request) {
        RelacionLaboral creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/relaciones-laborales/" + creado.getIdRelacionLaboral())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public RelacionLaboral actualizar(@PathVariable Long id, @Valid @RequestBody CatalogoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
