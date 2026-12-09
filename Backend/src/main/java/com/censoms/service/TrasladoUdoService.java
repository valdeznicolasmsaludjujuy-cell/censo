package com.censoms.service;

import com.censoms.domain.Legajo;
import com.censoms.domain.TrasladoUdo;
import com.censoms.domain.UdoPresupuestaria;
import com.censoms.dto.TrasladoUdoResponse;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.LegajoRepository;
import com.censoms.repository.TrasladoUdoRepository;
import com.censoms.repository.UdoPresupuestariaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class TrasladoUdoService {

    private final TrasladoUdoRepository trasladoRepository;
    private final LegajoRepository legajoRepository;
    private final UdoPresupuestariaRepository udoRepository;
    private final UdoScopeService udoScopeService;
    private final HistorialLaboralService historialLaboralService;

    public TrasladoUdoService(
            TrasladoUdoRepository trasladoRepository,
            LegajoRepository legajoRepository,
            UdoPresupuestariaRepository udoRepository,
            UdoScopeService udoScopeService,
            HistorialLaboralService historialLaboralService) {
        this.trasladoRepository = trasladoRepository;
        this.legajoRepository = legajoRepository;
        this.udoRepository = udoRepository;
        this.udoScopeService = udoScopeService;
        this.historialLaboralService = historialLaboralService;
    }

    @Transactional
    public TrasladoUdoResponse solicitar(Long idPersona, Long idUdoDestino, boolean afectado) {
        if (!afectado) {
            throw new IllegalArgumentException("El legajo debe estar marcado como afectado para trasladarlo");
        }
        udoScopeService.requirePerson(idPersona);
        Legajo legajo = legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(idPersona)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La persona no tiene un legajo para trasladar"));
        UdoPresupuestaria udoOrigen = legajo.getUdo();
        if (udoOrigen == null || Objects.equals(udoOrigen.getIdUdo(), idUdoDestino)) {
            throw new IllegalArgumentException("Seleccioná una UDO de destino diferente a la actual");
        }
        if (trasladoRepository.existsByIdLegajoAndEstado(
                legajo.getIdLegajo(), TrasladoUdo.Estado.PENDIENTE)) {
            throw new IllegalArgumentException("El legajo ya tiene un traslado pendiente de verificación");
        }

        UdoPresupuestaria udoDestino = udoRepository.findById(idUdoDestino)
                .orElseThrow(() -> new ResourceNotFoundException("No existe UDO con id " + idUdoDestino));
        if (!udoDestino.isEstado()) {
            throw new IllegalArgumentException("No se puede trasladar a una UDO inactiva");
        }

        boolean afectadoAnterior = legajo.isAfectado();
        if (!afectadoAnterior) {
            legajo.setAfectado(true);
            legajo.setControlado(false);
            legajo.setControladoAt(null);
            legajoRepository.save(legajo);
            historialLaboralService.registrarCambioUdo(legajo, udoOrigen, false);
        }

        TrasladoUdo traslado = new TrasladoUdo();
        traslado.setIdLegajo(legajo.getIdLegajo());
        traslado.setIdPersona(idPersona);
        traslado.setUdoOrigen(udoOrigen);
        traslado.setUdoDestino(udoDestino);
        traslado.setSolicitadoPor(currentUsername());
        return response(trasladoRepository.save(traslado), legajo.getPersona().getApellidoNombre(),
                legajo.getPersona().getDni());
    }

    @Transactional(readOnly = true)
    public List<TrasladoUdoResponse> listarPendientesDestino() {
        UdoScopeService.Scope scope = udoScopeService.currentScope();
        if (scope.all()) {
            return trasladoRepository.findByEstadoOrderBySolicitadoAtAsc(TrasladoUdo.Estado.PENDIENTE)
                    .stream()
                    .map(this::response)
                    .toList();
        }
        if (scope.idUdo() == null) return List.of();
        return trasladoRepository.findByUdoDestino_IdUdoAndEstadoOrderBySolicitadoAtAsc(
                        scope.idUdo(), TrasladoUdo.Estado.PENDIENTE)
                .stream()
                .map(this::response)
                .toList();
    }

    @Transactional
    public TrasladoUdoResponse resolver(Long idTraslado, boolean aceptado) {
        TrasladoUdo traslado = trasladoRepository.findById(idTraslado)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el traslado solicitado"));
        udoScopeService.requireUdo(traslado.getUdoDestino().getIdUdo());
        if (traslado.getEstado() != TrasladoUdo.Estado.PENDIENTE) {
            throw new IllegalArgumentException("El traslado ya fue verificado");
        }

        Legajo legajo = legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(
                        traslado.getIdPersona())
                .filter(actual -> Objects.equals(actual.getIdLegajo(), traslado.getIdLegajo()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "El legajo cambió mientras el traslado esperaba verificación"));
        if (legajo.getUdo() == null
                || !Objects.equals(legajo.getUdo().getIdUdo(), traslado.getUdoOrigen().getIdUdo())) {
            throw new IllegalArgumentException("La UDO del legajo cambió mientras esperaba verificación");
        }
        if (aceptado) {
            if (!traslado.getUdoDestino().isEstado()) {
                throw new IllegalArgumentException("No se puede aceptar el traslado a una UDO inactiva");
            }
            legajo.setUdo(traslado.getUdoDestino());
            legajo.setSecretaria(null);
            legajo.setDireccion(null);
            legajo.setUnidad(null);
            legajo.setSector(null);
            legajo.setDependenciaRef(null);
            legajo.setControlado(false);
            legajo.setControladoAt(null);
            legajoRepository.save(legajo);
            historialLaboralService.registrarCambioUdo(legajo, traslado.getUdoOrigen(), true);
            traslado.setEstado(TrasladoUdo.Estado.ACEPTADO);
        } else {
            traslado.setEstado(TrasladoUdo.Estado.RECHAZADO);
        }
        traslado.setResueltoPor(currentUsername());
        traslado.setResueltoAt(LocalDateTime.now());
        trasladoRepository.save(traslado);
        return response(traslado, legajo.getPersona().getApellidoNombre(), legajo.getPersona().getDni());
    }

    @Transactional
    public void eliminarPorPersona(Long idPersona) {
        trasladoRepository.deleteByIdPersona(idPersona);
    }

    private TrasladoUdoResponse response(TrasladoUdo traslado) {
        Legajo legajo = legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(
                        traslado.getIdPersona())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el legajo del traslado"));
        return response(traslado, legajo.getPersona().getApellidoNombre(), legajo.getPersona().getDni());
    }

    private TrasladoUdoResponse response(TrasladoUdo traslado, String apellidoNombre, String dni) {
        return new TrasladoUdoResponse(
                traslado.getIdTraslado(),
                traslado.getIdLegajo(),
                traslado.getIdPersona(),
                apellidoNombre,
                dni,
                traslado.getUdoOrigen().getIdUdo(),
                udoLabel(traslado.getUdoOrigen()),
                traslado.getUdoDestino().getIdUdo(),
                udoLabel(traslado.getUdoDestino()),
                traslado.getEstado().name(),
                traslado.getSolicitadoAt());
    }

    private String udoLabel(UdoPresupuestaria udo) {
        return udo.getCodigo() + " - " + udo.getDescripcion();
    }

    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("No se pudo identificar al usuario que verifica el traslado");
        }
        return authentication.getName();
    }
}
