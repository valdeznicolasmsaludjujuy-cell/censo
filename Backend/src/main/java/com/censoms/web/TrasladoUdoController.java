package com.censoms.web;

import com.censoms.dto.DecisionTrasladoRequest;
import com.censoms.dto.TrasladoUdoRequest;
import com.censoms.dto.TrasladoUdoResponse;
import com.censoms.service.TrasladoUdoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/legajos/traslados")
public class TrasladoUdoController {

    private final TrasladoUdoService service;

    public TrasladoUdoController(TrasladoUdoService service) {
        this.service = service;
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasAuthority('PERSONAS_READ')")
    public List<TrasladoUdoResponse> listarPendientes() {
        return service.listarPendientesDestino();
    }

    @PostMapping("/persona/{idPersona}")
    @PreAuthorize("hasAuthority('PERSONAS_WRITE')")
    public TrasladoUdoResponse solicitar(
            @PathVariable Long idPersona,
            @Valid @RequestBody TrasladoUdoRequest request) {
        return service.solicitar(idPersona, request.idUdoDestino(), request.afectado());
    }

    @PostMapping("/{idTraslado}/decision")
    @PreAuthorize("hasAuthority('PERSONAS_WRITE')")
    public TrasladoUdoResponse resolver(
            @PathVariable Long idTraslado,
            @Valid @RequestBody DecisionTrasladoRequest request) {
        return service.resolver(idTraslado, request.aceptado());
    }
}
