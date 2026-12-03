package com.censoms.web;

import com.censoms.domain.Escalafon;
import com.censoms.dto.CatalogoRequest;
import com.censoms.service.EscalafonService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/escalafones")
public class EscalafonController {
    private final EscalafonService service;
    public EscalafonController(EscalafonService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ESCALAFON_READ','ESCALAFON_WRITE','ROLES_READ')")
    public List<Escalafon> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ESCALAFON_READ','ESCALAFON_WRITE','ROLES_READ')")
    public Escalafon buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ESCALAFON_WRITE','ROLES_WRITE')")
    public ResponseEntity<Escalafon> crear(@Valid @RequestBody CatalogoRequest request) {
        Escalafon creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/escalafones/" + creado.getIdEscalafon())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ESCALAFON_WRITE','ROLES_WRITE')")
    public Escalafon actualizar(@PathVariable Long id, @Valid @RequestBody CatalogoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ESCALAFON_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
