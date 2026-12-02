package com.censoms.web;

import com.censoms.domain.Legajo;
import com.censoms.service.LegajoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/legajos")
public class LegajoController {

    private final LegajoService service;

    public LegajoController(LegajoService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERSONAS_READ')")
    public List<Legajo> listar() {
        return service.listar();
    }

    @GetMapping("/persona/{idPersona}")
    @PreAuthorize("hasAuthority('PERSONAS_READ')")
    public ResponseEntity<Legajo> buscarPorPersona(@PathVariable Long idPersona) {
        return ResponseEntity.of(service.buscarPorPersona(idPersona));
    }
}
