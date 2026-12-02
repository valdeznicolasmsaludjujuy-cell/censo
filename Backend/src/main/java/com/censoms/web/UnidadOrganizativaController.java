package com.censoms.web;

import com.censoms.domain.UnidadOrganizativa;
import com.censoms.dto.UnidadOrganizativaRequest;
import com.censoms.service.UnidadOrganizativaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/unidades")
public class UnidadOrganizativaController {
    private final UnidadOrganizativaService service;
    public UnidadOrganizativaController(UnidadOrganizativaService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public List<UnidadOrganizativa> listar(@RequestParam(required = false) Long idDireccion) {
        return idDireccion != null ? service.listarPorDireccion(idDireccion) : service.listar();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public UnidadOrganizativa buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<UnidadOrganizativa> crear(@Valid @RequestBody UnidadOrganizativaRequest request) {
        UnidadOrganizativa creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/unidades/" + creado.getIdUnidad())).body(creado);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public UnidadOrganizativa actualizar(@PathVariable Long id, @Valid @RequestBody UnidadOrganizativaRequest request) { return service.actualizar(id, request); }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
