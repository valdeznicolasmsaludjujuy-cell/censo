package com.censoms.service;

import com.censoms.domain.*;
import com.censoms.dto.LegajoRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
public class LegajoService {

    private final LegajoRepository legajoRepository;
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

    public LegajoService(
            LegajoRepository legajoRepository,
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
            TituloRepository tituloRepository) {
        this.legajoRepository = legajoRepository;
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
    }

    @Transactional(readOnly = true)
    public java.util.List<Legajo> listar() {
        return legajoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Legajo> buscarPorPersona(Long idPersona) {
        return legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(idPersona);
    }

    @Transactional
    public void eliminarPorPersona(Long idPersona) {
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
        legajo.setPersona(persona);
        if (request != null) {
            legajo.setUdo(encontrar(udoRepository, request.getIdUdo(), "UDO"));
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
        }
        validarJerarquia(legajo);
        return legajoRepository.save(legajo);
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
