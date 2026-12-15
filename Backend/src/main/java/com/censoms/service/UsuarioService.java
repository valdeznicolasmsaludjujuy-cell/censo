package com.censoms.service;

import com.censoms.domain.Rol;
import com.censoms.domain.Usuario;
import com.censoms.dto.UsuarioRequest;
import com.censoms.dto.UsuarioResponse;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.RolRepository;
import com.censoms.repository.UdoPresupuestariaRepository;
import com.censoms.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UdoPresupuestariaRepository udoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            UdoPresupuestariaRepository udoRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.udoRepository = udoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        return toResponse(getUsuario(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String username = normalizeUsername(request.getUsername());
        if (usuarioRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Ya existe un usuario con nombre de usuario " + username);
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria al crear un usuario");
        }
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setApellidoNombre(request.getApellidoNombre().trim());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setEnabled(request.isEnabled());
        usuario.setMustChangePassword(request.isMustChangePassword());
        Set<Rol> roles = resolveRoles(request.getRoles());
        usuario.setRoles(roles);
        assignUdoScope(usuario, request, roles);
        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = getUsuario(id);
        String username = normalizeUsername(request.getUsername());
        if (!username.equals(usuario.getUsername()) && usuarioRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Ya existe un usuario con nombre de usuario " + username);
        }
        usuario.setUsername(username);
        usuario.setApellidoNombre(request.getApellidoNombre().trim());
        usuario.setEnabled(request.isEnabled());
        usuario.setMustChangePassword(request.isMustChangePassword());
        Set<Rol> roles = resolveRoles(request.getRoles());
        usuario.setRoles(roles);
        assignUdoScope(usuario, request, roles);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioRepository.delete(getUsuario(id));
    }

    private Usuario getUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con id " + id));
    }

    private Set<Rol> resolveRoles(Set<String> codigos) {
        if (codigos == null || codigos.isEmpty()) {
            throw new IllegalArgumentException("Debe asignar al menos un rol");
        }
        return codigos.stream()
                .map(c -> rolRepository.findByCodigo(c.trim().toUpperCase())
                        .orElseThrow(() -> new ResourceNotFoundException("No existe el rol " + c)))
                .collect(Collectors.toSet());
    }

    private void assignUdoScope(Usuario usuario, UsuarioRequest request, Set<Rol> roles) {
        boolean administrador = roles.stream().anyMatch(rol -> "ADMIN".equals(rol.getCodigo()));
        if (administrador) {
            usuario.setUdo(request.getIdUdo() == null
                    ? null
                    : udoRepository.findById(request.getIdUdo())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "No existe UDO con id " + request.getIdUdo())));
            usuario.setTodasUdos(true);
            return;
        }
        if (request.isTodasUdos() && request.getIdUdo() != null) {
            throw new IllegalArgumentException("Elegí una UDO específica o todas las UDO, no ambas opciones");
        }
        usuario.setTodasUdos(request.isTodasUdos());
        usuario.setUdo(request.isTodasUdos() || request.getIdUdo() == null
                ? null
                : udoRepository.findById(request.getIdUdo())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "No existe UDO con id " + request.getIdUdo())));
    }

    private String normalizeUsername(String username) {
        return username.toLowerCase().trim();
    }

    private UsuarioResponse toResponse(Usuario u) {
        boolean todasUdos = u.isTodasUdos()
                || u.getRoles().stream().anyMatch(rol -> "ADMIN".equals(rol.getCodigo()));
        return new UsuarioResponse(u.getIdUsuario(), u.getUsername(), u.getApellidoNombre(), u.isEnabled(),
                u.isMustChangePassword(),
                u.getUdo() == null ? null : u.getUdo().getIdUdo(),
                u.getUdo() == null ? null : u.getUdo().getDescripcion(),
                todasUdos,
                u.getRoles().stream().map(Rol::getCodigo).collect(Collectors.toSet()));
    }
}
