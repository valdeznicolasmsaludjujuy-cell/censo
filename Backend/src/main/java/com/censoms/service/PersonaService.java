package com.censoms.service;

import com.censoms.domain.Persona;
import com.censoms.domain.Legajo;
import com.censoms.dto.LegajoRequest;
import com.censoms.dto.PersonaRequest;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.PersonaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PersonaService {

    private final PersonaRepository repository;
    private final LegajoService legajoService;
    private final NovedadService novedadService;
    private final UdoScopeService udoScopeService;
    private final TrasladoUdoService trasladoUdoService;

    public PersonaService(
            PersonaRepository repository,
            LegajoService legajoService,
            NovedadService novedadService,
            UdoScopeService udoScopeService,
            TrasladoUdoService trasladoUdoService) {
        this.repository = repository;
        this.legajoService = legajoService;
        this.novedadService = novedadService;
        this.udoScopeService = udoScopeService;
        this.trasladoUdoService = trasladoUdoService;
    }

    public List<Persona> listar() {
        UdoScopeService.Scope scope = udoScopeService.currentScope();
        if (scope.all()) return repository.findAll();
        if (scope.idUdo() == null) return List.of();
        return repository.findAllByLatestLegajoUdoId(scope.idUdo());
    }

    public Persona buscarPorId(Long id) {
        Persona persona = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una persona con id " + id));
        udoScopeService.requirePerson(persona.getIdPersona());
        return persona;
    }

    public Persona buscarPorDni(String dni) {
        Persona persona = repository.findByDni(dni)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una persona con DNI " + dni));
        udoScopeService.requirePerson(persona.getIdPersona());
        return persona;
    }

    @Transactional
    public Persona crear(PersonaRequest request) {
        udoScopeService.requireUdo(request.getLegajo() == null ? null : request.getLegajo().getIdUdo());
        if (request.getDni() != null && repository.existsByDni(request.getDni())) {
            throw new DuplicateResourceException("Ya existe una persona con DNI " + request.getDni());
        }
        Persona persona = repository.save(toEntity(request, new Persona()));
        guardarLegajoYNovedad(persona, request);
        return persona;
    }

    @Transactional
    public Persona actualizar(Long id, PersonaRequest request) {
        Persona persona = buscarPorId(id);
        if (request.getLegajo() != null) {
            Legajo legajoActual = legajoService.buscarPorPersona(id).orElse(null);
            if (legajoActual != null && request.getLegajo().getIdUdo() != null
                    && !request.getLegajo().getIdUdo().equals(
                    legajoActual.getUdo() == null ? null : legajoActual.getUdo().getIdUdo())) {
                throw new IllegalArgumentException(
                        "Solicitá un traslado y esperá la verificación de la UDO de destino");
            }
            udoScopeService.requireUdo(request.getLegajo().getIdUdo());
        }
        if (request.getDni() != null
                && !request.getDni().equals(persona.getDni())
                && repository.existsByDni(request.getDni())) {
            throw new DuplicateResourceException("Ya existe una persona con DNI " + request.getDni());
        }
        Persona actualizada = repository.save(toEntity(request, persona));
        guardarLegajoYNovedad(actualizada, request);
        return actualizada;
    }

    @Transactional
    public Legajo setControlado(Long id, boolean controlado) {
        buscarPorId(id);
        return legajoService.setControlado(id, controlado);
    }

    @Transactional
    public void eliminar(Long id) {
        Persona persona = buscarPorId(id);
        novedadService.eliminarPorPersona(id);
        trasladoUdoService.eliminarPorPersona(id);
        legajoService.eliminarPorPersona(id);
        repository.delete(persona);
    }

    private Persona toEntity(PersonaRequest request, Persona persona) {
        persona.setApellidoNombre(request.getApellidoNombre());
        persona.setDni(request.getDni());
        persona.setCuil(request.getCuil());
        persona.setSexo(request.getSexo());
        persona.setFechaNacimiento(request.getFechaNacimiento());
        persona.setTitulo(request.getTitulo());
        return persona;
    }

    private void guardarLegajoYNovedad(Persona persona, PersonaRequest request) {
        List<com.censoms.dto.NovedadRequest> novedades = request.getNovedades();
        boolean sincronizarNovedades = novedades != null;
        if (novedades == null) {
            novedades = request.getNovedad() == null ? List.of() : List.of(request.getNovedad());
        } else if (request.getNovedad() != null) {
            throw new IllegalArgumentException("Enviá las novedades en una sola propiedad");
        }
        if (request.getLegajo() == null && novedades.isEmpty() && !sincronizarNovedades) {
            return;
        }
        LegajoRequest legajoRequest = request.getLegajo();
        Legajo legajo = legajoService.guardar(persona, legajoRequest, !novedades.isEmpty());
        if (legajo == null) {
            return;
        }
        if (sincronizarNovedades) {
            novedadService.sincronizarPorPersona(legajo, novedades);
            return;
        }
        for (com.censoms.dto.NovedadRequest novedad : novedades) {
            novedadService.crear(legajo, novedad);
        }
    }
}
