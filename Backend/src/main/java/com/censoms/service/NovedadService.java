package com.censoms.service;

import com.censoms.domain.Legajo;
import com.censoms.domain.Novedad;
import com.censoms.dto.NovedadRequest;
import com.censoms.dto.NovedadResponse;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.NovedadRepository;
import com.censoms.repository.TipoNovedadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class NovedadService {

    private final NovedadRepository repository;
    private final TipoNovedadRepository tipoNovedadRepository;
    private final UdoScopeService udoScopeService;

    public NovedadService(
            NovedadRepository repository,
            TipoNovedadRepository tipoNovedadRepository,
            UdoScopeService udoScopeService) {
        this.repository = repository;
        this.tipoNovedadRepository = tipoNovedadRepository;
        this.udoScopeService = udoScopeService;
    }

    @Transactional
    public Novedad crear(Legajo legajo, NovedadRequest request) {
        udoScopeService.requirePerson(legajo.getPersona().getIdPersona());
        return repository.save(completarNovedad(legajo, new Novedad(), request));
    }

    @Transactional
    public void sincronizarPorPersona(Legajo legajo, List<NovedadRequest> solicitudes) {
        udoScopeService.requirePerson(legajo.getPersona().getIdPersona());
        List<Novedad> existentes = repository.findByLegajo_Persona_IdPersonaOrderByFechaDesdeAscIdNovedadAsc(
                legajo.getPersona().getIdPersona());
        Map<Long, Novedad> existentesPorId = new HashMap<>();
        for (Novedad existente : existentes) {
            existentesPorId.put(existente.getIdNovedad(), existente);
        }

        Set<Long> conservadas = new HashSet<>();
        for (NovedadRequest solicitud : solicitudes) {
            Novedad novedad;
            if (solicitud.getIdNovedad() == null) {
                novedad = new Novedad();
            } else {
                novedad = existentesPorId.get(solicitud.getIdNovedad());
                if (novedad == null) {
                    throw new IllegalArgumentException("La novedad no pertenece a la persona");
                }
                if (!conservadas.add(solicitud.getIdNovedad())) {
                    throw new IllegalArgumentException("La solicitud contiene novedades repetidas");
                }
            }
            repository.save(completarNovedad(legajo, novedad, solicitud));
        }

        repository.deleteAll(existentes.stream()
                .filter(novedad -> !conservadas.contains(novedad.getIdNovedad()))
                .toList());
    }

    @Transactional(readOnly = true)
    public List<NovedadResponse> listarPorPersona(Long idPersona) {
        udoScopeService.requirePerson(idPersona);
        return repository.findByLegajo_Persona_IdPersonaOrderByFechaDesdeAscIdNovedadAsc(idPersona)
                .stream()
                .map(novedad -> new NovedadResponse(
                        novedad.getIdNovedad(),
                        novedad.getTipoNovedad().getIdTipoNovedad(),
                        novedad.getTipoNovedad().getDescripcion(),
                        novedad.getFechaDesde(),
                        novedad.getFechaHasta(),
                        novedad.getDias(),
                        novedad.getObservaciones()))
                .toList();
    }

    @Transactional
    public void eliminarPorPersona(Long idPersona) {
        repository.deleteByLegajo_Persona_IdPersona(idPersona);
    }

    private Novedad completarNovedad(Legajo legajo, Novedad novedad, NovedadRequest request) {
        if (request.getFechaHasta().isBefore(request.getFechaDesde())) {
            throw new IllegalArgumentException("La fecha hasta no puede ser anterior a la fecha desde");
        }

        novedad.setLegajo(legajo);
        novedad.setTipoNovedad(tipoNovedadRepository.findById(request.getIdTipoNovedad())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe tipo de novedad con id " + request.getIdTipoNovedad())));
        novedad.setFechaDesde(request.getFechaDesde());
        novedad.setFechaHasta(request.getFechaHasta());
        novedad.setObservaciones(request.getObservaciones());
        return novedad;
    }
}
