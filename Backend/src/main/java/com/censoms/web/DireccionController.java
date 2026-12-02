package com.censoms.web;

import com.censoms.domain.Direccion;
import com.censoms.dto.DireccionRequest;
import com.censoms.service.DireccionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/direcciones")
public class DireccionController {
    private final DireccionService service;
    public DireccionController(DireccionService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public List<Direccion> listar(@RequestParam(required = false) Long idSecretaria) {
        return idSecretaria != null ? service.listarPorSecretaria(idSecretaria) : service.listar();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public Direccion buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Direccion> crear(@Valid @RequestBody DireccionRequest request) {
        Direccion creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/direcciones/" + creado.getIdDireccion())).body(creado);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public Direccion actualizar(@PathVariable Long id, @Valid @RequestBody DireccionRequest request) { return service.actualizar(id, request); }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
