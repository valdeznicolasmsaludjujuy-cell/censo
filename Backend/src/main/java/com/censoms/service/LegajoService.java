package com.censoms.service;

import com.censoms.domain.*;
import com.censoms.dto.LegajoAdicionalRequest;
import com.censoms.dto.LegajoRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class LegajoService {

    private final LegajoRepository legajoRepository;
    private final AdicionalRepository adicionalRepository;
    private final TipoAdicionalRepository tipoAdicionalRepository;
    private final SectorRepository sectorRepository;
    private final RelacionLaboralRepository relacionLaboralRepository;
    private final CategoriaRepository categoriaRepository;
    private final AgrupamientoRepository agrupamientoRepository;
    private final FuncionRepository funcionRepository;
    private final DependenciaRepository dependenciaRepository;
    private final UdoPresupuestariaRepository udoRepository;
    private final SecretariaRepository secretariaRepository;
    private final DireccionRepository direccionRepository;
    private final UnidadOrganizativaRepository unidadRepository;
    private final TituloRepository tituloRepository;
    private final UdoScopeService udoScopeService;
    private final HistorialLaboralService historialLaboralService;
    private final TrasladoUdoRepository trasladoUdoRepository;

    public LegajoService(
            LegajoRepository legajoRepository,
            AdicionalRepository adicionalRepository,
            TipoAdicionalRepository tipoAdicionalRepository,
            SectorRepository sectorRepository,
            RelacionLaboralRepository relacionLaboralRepository,
            CategoriaRepository categoriaRepository,
            AgrupamientoRepository agrupamientoRepository,
            FuncionRepository funcionRepository,
            DependenciaRepository dependenciaRepository,
            UdoPresupuestariaRepository udoRepository,
            SecretariaRepository secretariaRepository,
            DireccionRepository direccionRepository,
            UnidadOrganizativaRepository unidadRepository,
            TituloRepository tituloRepository,
            UdoScopeService udoScopeService,
            HistorialLaboralService historialLaboralService,
            TrasladoUdoRepository trasladoUdoRepository) {
        this.legajoRepository = legajoRepository;
        this.adicionalRepository = adicionalRepository;
        this.tipoAdicionalRepository = tipoAdicionalRepository;
        this.sectorRepository = sectorRepository;
        this.relacionLaboralRepository = relacionLaboralRepository;
        this.categoriaRepository = categoriaRepository;
        this.agrupamientoRepository = agrupamientoRepository;
        this.funcionRepository = funcionRepository;
        this.dependenciaRepository = dependenciaRepository;
        this.udoRepository = udoRepository;
        this.secretariaRepository = secretariaRepository;
        this.direccionRepository = direccionRepository;
        this.unidadRepository = unidadRepository;
        this.tituloRepository = tituloRepository;
        this.udoScopeService = udoScopeService;
        this.historialLaboralService = historialLaboralService;
        this.trasladoUdoRepository = trasladoUdoRepository;
    }

    @Transactional(readOnly = true)
    public List<Legajo> listar() {
        UdoScopeService.Scope scope = udoScopeService.currentScope();
        if (scope.all()) return incluirUdoAnterior(legajoRepository.findAll());
        if (scope.idUdo() == null) return List.of();
        return incluirUdoAnterior(legajoRepository.findLatestByUdoId(scope.idUdo()));
    }

    @Transactional(readOnly = true)
    public Optional<Legajo> buscarPorPersona(Long idPersona) {
        return legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(idPersona)
                .filter(legajo -> udoScopeService.canAccessUdo(
                        legajo.getUdo() == null ? null : legajo.getUdo().getIdUdo()))
                .map(this::incluirUdoAnterior);
    }

    private List<Legajo> incluirUdoAnterior(List<Legajo> legajos) {
        if (legajos.isEmpty()) return legajos;
        Collection<Long> ids = legajos.stream().map(Legajo::getIdLegajo).toList();
        Map<Long, UdoPresupuestaria> udoPorLegajo = new HashMap<>();
        trasladoUdoRepository.findByIdLegajoInAndEstadoOrderByIdTrasladoDesc(
                        ids, TrasladoUdo.Estado.ACEPTADO)
                .forEach(traslado -> udoPorLegajo.putIfAbsent(
                        traslado.getIdLegajo(), traslado.getUdoOrigen()));
        legajos.forEach(legajo -> legajo.setUdoAnterior(udoPorLegajo.get(legajo.getIdLegajo())));
        return legajos;
    }

    private Legajo incluirUdoAnterior(Legajo legajo) {
        trasladoUdoRepository.findFirstByIdLegajoAndEstadoOrderByIdTrasladoDesc(
                        legajo.getIdLegajo(), TrasladoUdo.Estado.ACEPTADO)
                .map(TrasladoUdo::getUdoOrigen)
                .ifPresent(legajo::setUdoAnterior);
        return legajo;
    }

    @Transactional
    public void eliminarPorPersona(Long idPersona) {
        historialLaboralService.eliminarPorPersona(idPersona);
        legajoRepository.deleteByPersona_IdPersona(idPersona);
    }

    @Transactional
    public Legajo guardar(Persona persona, LegajoRequest request, boolean crearSiNoExiste) {
        Optional<Legajo> existente = buscarPorPersona(persona.getIdPersona());
        if (request == null) {
            if (existente.isPresent()) {
                return existente.get();
            }
            if (!crearSiNoExiste) {
                return null;
            }
        } else if (!request.hasValues() && existente.isEmpty() && !crearSiNoExiste) {
            return null;
        }
        Legajo legajo = existente.orElseGet(Legajo::new);
        boolean eraLegajoExistente = existente.isPresent();
        UdoPresupuestaria udoAnterior = legajo.getUdo();
        boolean afectadoAnterior = legajo.isAfectado();
        legajo.setPersona(persona);
        if (request != null) {
            if (request.getFechaDesde() != null) {
                legajo.setFechaDesde(request.getFechaDesde());
            }
            legajo.setFechaHasta(request.getFechaHasta());
            if (request.getAdicionales() != null) {
                legajo.setAdicionales(sincronizarAdicionales(legajo, request.getAdicionales()));
            }
            legajo.setUdo(encontrar(udoRepository, request.getIdUdo(), "UDO"));
            if (request.getAfectado() != null) {
                legajo.setAfectado(request.getAfectado());
            }
            legajo.setSecretaria(encontrar(secretariaRepository, request.getIdSecretaria(), "secretaría"));
            legajo.setDireccion(encontrar(direccionRepository, request.getIdDireccion(), "dirección"));
            legajo.setUnidad(encontrar(unidadRepository, request.getIdUnidad(), "unidad organizativa"));
            legajo.setSector(encontrar(sectorRepository, request.getIdSector(), "sector"));
            legajo.setRelacionLaboral(encontrar(relacionLaboralRepository, request.getIdRelacionLaboral(), "relación laboral"));
            legajo.setCategoria(encontrar(categoriaRepository, request.getIdCategoria(), "categoría"));
            legajo.setAgrupamiento(encontrar(agrupamientoRepository, request.getIdAgrupamiento(), "agrupamiento"));
            legajo.setFuncion(encontrar(funcionRepository, request.getIdFuncion(), "función"));
            legajo.setDependenciaRef(encontrar(dependenciaRepository, request.getIdDependencia(), "dependencia"));
            legajo.setTitulo(encontrar(tituloRepository, request.getIdTitulo(), "título"));
            if (request.getControlado() != null) {
                legajo.setControlado(request.getControlado());
                legajo.setControladoAt(request.getControlado()
                        ? LocalDateTime.now()
                        : null);
            }
        }
        if (legajo.isAfectado() && legajo.getUdo() == null) {
            throw new IllegalArgumentException("Seleccioná una UDO para marcar el legajo como afectado");
        }
        if (legajo.getFechaHasta() != null && legajo.getFechaDesde() != null
                && legajo.getFechaHasta().isBefore(legajo.getFechaDesde())) {
            throw new IllegalArgumentException("La fecha de baja no puede ser anterior a la fecha de ingreso");
        }
        validarJerarquia(legajo);
        Legajo guardado = legajoRepository.save(legajo);
        if (eraLegajoExistente || guardado.isAfectado()) {
            historialLaboralService.registrarCambioUdo(guardado, udoAnterior, afectadoAnterior);
        }
        return guardado;
    }

    @Transactional
    public Legajo setControlado(Long idPersona, boolean controlado) {
        Legajo legajo = buscarPorPersona(idPersona)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el legajo de la persona " + idPersona));
        legajo.setControlado(controlado);
        legajo.setControladoAt(controlado ? LocalDateTime.now() : null);
        return legajoRepository.save(legajo);
    }

    private List<LegajoAdicional> sincronizarAdicionales(
            Legajo legajo,
            List<LegajoAdicionalRequest> solicitudes) {
        List<LegajoAdicional> adicionales = new ArrayList<>();
        HashSet<Long> categoriasRepetidas = new HashSet<>();
        for (LegajoAdicionalRequest solicitud : solicitudes) {
            if (solicitud == null || solicitud.getIdAdicional() == null) {
                throw new IllegalArgumentException("La categoría del adicional es obligatoria");
            }
            if (!categoriasRepetidas.add(solicitud.getIdAdicional())) {
                throw new IllegalArgumentException("No se puede repetir una categoría de adicional");
            }
            Adicional adicional = encontrar(adicionalRepository, solicitud.getIdAdicional(), "adicional");
            TipoAdicional tipo = solicitud.getIdTipoAdicional() == null
                    ? null
                    : encontrar(tipoAdicionalRepository, solicitud.getIdTipoAdicional(), "tipo de adicional");
            if (tipo != null && !Objects.equals(
                    tipo.getAdicional().getIdAdicional(), adicional.getIdAdicional())) {
                throw new IllegalArgumentException("El tipo seleccionado no corresponde al adicional");
            }
            if (tipo == null && !tipoAdicionalRepository
                    .findByAdicional_IdAdicionalAndEstadoTrueOrderByDescripcionAsc(adicional.getIdAdicional())
                    .isEmpty()) {
                throw new IllegalArgumentException("Seleccioná un tipo para " + adicional.getDescripcion());
            }
            LegajoAdicional asignacion = new LegajoAdicional();
            asignacion.setLegajo(legajo);
            asignacion.setAdicional(adicional);
            asignacion.setTipoAdicional(tipo);
            adicionales.add(asignacion);
        }
        return adicionales;
    }

    private void validarJerarquia(Legajo legajo) {
        if (legajo.getSecretaria() != null
                && (legajo.getUdo() == null
                || !Objects.equals(legajo.getSecretaria().getUdo().getIdUdo(), legajo.getUdo().getIdUdo()))) {
            throw new IllegalArgumentException("La secretaría no corresponde a la UDO seleccionada");
        }
        if (legajo.getDireccion() != null
                && (legajo.getSecretaria() == null
                || !Objects.equals(legajo.getDireccion().getSecretaria().getIdSecretaria(),
                legajo.getSecretaria().getIdSecretaria()))) {
            throw new IllegalArgumentException("La dirección no corresponde a la secretaría seleccionada");
        }
        if (legajo.getUnidad() != null
                && (legajo.getDireccion() == null
                || !Objects.equals(legajo.getUnidad().getDireccion().getIdDireccion(),
                legajo.getDireccion().getIdDireccion()))) {
            throw new IllegalArgumentException("La unidad no corresponde a la dirección seleccionada");
        }
        if (legajo.getSector() != null
                && (legajo.getUnidad() == null
                || !Objects.equals(legajo.getSector().getUnidad().getIdUnidad(), legajo.getUnidad().getIdUnidad()))) {
            throw new IllegalArgumentException("El sector no corresponde a la unidad seleccionada");
        }
    }

    private <T> T encontrar(JpaRepository<T, Long> repository, Long id, String nombre) {
        if (id == null) {
            return null;
        }
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe " + nombre + " con id " + id));
    }
}
