package com.censoms.web;

import com.censoms.domain.Funcion;
import com.censoms.dto.CatalogoRequest;
import com.censoms.service.FuncionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/funciones")
public class FuncionController {
    private final FuncionService service;
    public FuncionController(FuncionService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','FUNCION_READ','FUNCION_WRITE','ROLES_READ')")
    public List<Funcion> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERSONAS_READ','FUNCION_READ','FUNCION_WRITE','ROLES_READ')")
    public Funcion buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('FUNCION_WRITE','ROLES_WRITE')")
    public ResponseEntity<Funcion> crear(@Valid @RequestBody CatalogoRequest request) {
        Funcion creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/funciones/" + creado.getIdFuncion())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('FUNCION_WRITE','ROLES_WRITE')")
    public Funcion actualizar(@PathVariable Long id, @Valid @RequestBody CatalogoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('FUNCION_WRITE','ROLES_WRITE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
