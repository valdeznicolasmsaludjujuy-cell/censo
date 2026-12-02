package com.censoms.service;

import com.censoms.domain.Rol;
import com.censoms.domain.Usuario;
import com.censoms.dto.UsuarioRequest;
import com.censoms.dto.UsuarioResponse;
import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.RolRepository;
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
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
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
        String email = normalizeEmail(request.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Ya existe un usuario con email " + email);
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria al crear un usuario");
        }
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setApellidoNombre(request.getApellidoNombre().trim());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setEnabled(request.isEnabled());
        usuario.setMustChangePassword(request.isMustChangePassword());
        usuario.setRoles(resolveRoles(request.getRoles()));
        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = getUsuario(id);
        String email = normalizeEmail(request.getEmail());
        if (!email.equals(usuario.getEmail()) && usuarioRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Ya existe un usuario con email " + email);
        }
        usuario.setEmail(email);
        usuario.setApellidoNombre(request.getApellidoNombre().trim());
        usuario.setEnabled(request.isEnabled());
        usuario.setMustChangePassword(request.isMustChangePassword());
        usuario.setRoles(resolveRoles(request.getRoles()));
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

    private String normalizeEmail(String email) {
        return email.toLowerCase().trim();
    }

    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getIdUsuario(), u.getEmail(), u.getApellidoNombre(), u.isEnabled(),
                u.isMustChangePassword(), u.getRoles().stream().map(Rol::getCodigo).collect(Collectors.toSet()));
    }
}
