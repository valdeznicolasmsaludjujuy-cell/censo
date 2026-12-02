package com.censoms.web;

import com.censoms.domain.Categoria;
import com.censoms.dto.CategoriaRequest;
import com.censoms.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CategoriaService service;
    public CategoriaController(CategoriaService service) { this.service = service; }

    @GetMapping @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public List<Categoria> listar() { return service.listar(); }
    @GetMapping("/{id}") @PreAuthorize("hasAnyAuthority('PERSONAS_READ','ROLES_READ')")
    public Categoria buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Categoria> crear(@Valid @RequestBody CategoriaRequest request) {
        Categoria creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/categorias/" + creado.getIdCategoria())).body(creado);
    }
    @PutMapping("/{id}") @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public Categoria actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) { return service.actualizar(id, request); }
    @DeleteMapping("/{id}") @PreAuthorize("hasAnyAuthority('PERSONAS_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
