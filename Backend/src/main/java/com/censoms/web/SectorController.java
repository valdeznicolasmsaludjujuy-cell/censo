package com.censoms.web;

import com.censoms.domain.Sector;
import com.censoms.dto.SectorRequest;
import com.censoms.service.SectorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/sectores")
public class SectorController {
    private final SectorService service;
    public SectorController(SectorService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public List<Sector> listar(@RequestParam(required = false) Long idUnidad) {
        return idUnidad != null ? service.listarPorUnidad(idUnidad) : service.listar();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public Sector buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Sector> crear(@Valid @RequestBody SectorRequest request) {
        Sector creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/sectores/" + creado.getIdSector())).body(creado);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public Sector actualizar(@PathVariable Long id, @Valid @RequestBody SectorRequest request) { return service.actualizar(id, request); }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
