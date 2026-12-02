package com.censoms.web;

import com.censoms.dto.NovedadResponse;
import com.censoms.service.NovedadService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/novedades")
public class NovedadController {

    private final NovedadService service;

    public NovedadController(NovedadService service) {
        this.service = service;
    }

    @GetMapping("/persona/{idPersona}")
    @PreAuthorize("hasAuthority('PERSONAS_READ')")
    public List<NovedadResponse> listarPorPersona(@PathVariable Long idPersona) {
        return service.listarPorPersona(idPersona);
    }
}
