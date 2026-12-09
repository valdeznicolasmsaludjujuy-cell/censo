package com.censoms.web;

import com.censoms.domain.UdoPresupuestaria;
import com.censoms.dto.UdoRequest;
import com.censoms.service.UdoPresupuestariaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/udos")
public class UdoPresupuestariaController {
    private final UdoPresupuestariaService service;
    public UdoPresupuestariaController(UdoPresupuestariaService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public List<UdoPresupuestaria> listar() { return service.listar(); }

    @GetMapping("/destinos-traslado")
    @PreAuthorize("hasAuthority('PERSONAS_READ')")
    public List<UdoPresupuestaria> listarDestinosTraslado() {
        return service.listarDestinosTraslado();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public UdoPresupuestaria buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<UdoPresupuestaria> crear(@Valid @RequestBody UdoRequest request) {
        UdoPresupuestaria creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/udos/" + creado.getIdUdo())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public UdoPresupuestaria actualizar(@PathVariable Long id, @Valid @RequestBody UdoRequest request) { return service.actualizar(id, request); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
