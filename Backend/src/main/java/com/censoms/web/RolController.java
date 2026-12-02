package com.censoms.web;

import com.censoms.domain.Permiso;
import com.censoms.domain.Rol;
import com.censoms.repository.PermisoRepository;
import com.censoms.repository.RolRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ROLES_READ')")
public class RolController {

    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;

    public RolController(RolRepository rolRepository, PermisoRepository permisoRepository) {
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
    }

    @GetMapping("/roles")
    public List<Map<String, Object>> roles() {
        return rolRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/permisos")
    public List<Map<String, String>> permisos() {
        return permisoRepository.findAll().stream()
                .map(p -> Map.of("codigo", p.getCodigo(), "descripcion", p.getDescripcion() == null ? "" : p.getDescripcion()))
                .toList();
    }

    private Map<String, Object> toDto(Rol rol) {
        Set<String> permisos = rol.getPermisos().stream().map(Permiso::getCodigo).collect(Collectors.toSet());
        return Map.of(
                "idRol", rol.getIdRol(),
                "codigo", rol.getCodigo(),
                "nombre", rol.getNombre(),
                "descripcion", rol.getDescripcion() == null ? "" : rol.getDescripcion(),
                "permisos", permisos
        );
    }
}
