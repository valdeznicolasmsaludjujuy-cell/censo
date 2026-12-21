package com.censoms.web;

import com.censoms.domain.Legajo;
import com.censoms.domain.Persona;
import com.censoms.dto.ControladoRequest;
import com.censoms.dto.PersonaRequest;
import com.censoms.service.PersonaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/personas")
public class PersonaController {

    private final PersonaService service;

    public PersonaController(PersonaService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERSONAS_READ')")
    public List<Persona> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERSONAS_READ')")
    public Persona buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/dni/{dni}")
    @PreAuthorize("hasAuthority('PERSONAS_READ')")
    public Persona buscarPorDni(@PathVariable String dni) {
        return service.buscarPorDni(dni);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERSONAS_WRITE')")
    public ResponseEntity<Persona> crear(@Valid @RequestBody PersonaRequest request) {
        Persona creada = service.crear(request);
        return ResponseEntity.created(URI.create("/api/personas/" + creada.getIdPersona())).body(creada);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERSONAS_WRITE')")
    public Persona actualizar(@PathVariable Long id, @Valid @RequestBody PersonaRequest request) {
        return service.actualizar(id, request);
    }

    @PatchMapping("/{id}/controlado")
    @PreAuthorize("hasAuthority('PERSONAS_WRITE')")
    public Legajo setControlado(@PathVariable Long id,
                                @Valid @RequestBody ControladoRequest request) {
        return service.setControlado(id, request.getControlado());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERSONAS_DELETE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
