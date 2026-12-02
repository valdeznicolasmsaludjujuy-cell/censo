package com.censoms.web;

import com.censoms.domain.Secretaria;
import com.censoms.dto.SecretariaRequest;
import com.censoms.service.SecretariaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/secretarias")
public class SecretariaController {
    private final SecretariaService service;
    public SecretariaController(SecretariaService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public List<Secretaria> listar(@RequestParam(required = false) Long idUdo) {
        return idUdo != null ? service.listarPorUdo(idUdo) : service.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public Secretaria buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Secretaria> crear(@Valid @RequestBody SecretariaRequest request) {
        Secretaria creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/secretarias/" + creado.getIdSecretaria())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public Secretaria actualizar(@PathVariable Long id, @Valid @RequestBody SecretariaRequest request) { return service.actualizar(id, request); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
