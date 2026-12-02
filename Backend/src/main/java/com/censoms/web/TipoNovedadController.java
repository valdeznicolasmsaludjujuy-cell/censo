package com.censoms.web;

import com.censoms.domain.TipoNovedad;
import com.censoms.dto.CatalogoRequest;
import com.censoms.service.TipoNovedadService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tipos-novedad")
public class TipoNovedadController {
    private final TipoNovedadService service;
    public TipoNovedadController(TipoNovedadService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public List<TipoNovedad> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','CATALOGO_READ','CATALOGO_WRITE','ROLES_READ')")
    public TipoNovedad buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<TipoNovedad> crear(@Valid @RequestBody CatalogoRequest request) {
        TipoNovedad creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/tipos-novedad/" + creado.getIdTipoNovedad())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public TipoNovedad actualizar(@PathVariable Long id, @Valid @RequestBody CatalogoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CATALOGO_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
