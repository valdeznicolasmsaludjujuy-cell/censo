package com.censoms.config;

import com.censoms.domain.Permiso;
import com.censoms.domain.Rol;
import com.censoms.domain.Usuario;
import com.censoms.repository.PermisoRepository;
import com.censoms.repository.RolRepository;
import com.censoms.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedSecurityData(PermisoRepository permisoRepository,
                                       RolRepository rolRepository,
                                       UsuarioRepository usuarioRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {
            Map<String, Permiso> permisos = ensurePermisos(permisoRepository);
            Rol admin = ensureRol(rolRepository, "ADMIN", "Administrador", "Administra usuarios, roles y datos",
                    Set.copyOf(permisos.values()));
            ensureRol(rolRepository, "USUARIO", "Usuario común", "Acceso operativo básico",
                    Set.of(permisos.get("PERSONAS_READ"), permisos.get("PERSONAS_WRITE"),
                            permisos.get("PERSONAS_DELETE")));

            migrateLegacyUsernames(usuarioRepository);

            if (!usuarioRepository.existsByUsername("admin")) {
                Usuario adminUser = new Usuario();
                adminUser.setUsername("admin");
                adminUser.setApellidoNombre("Administrador");
                adminUser.setPasswordHash(passwordEncoder.encode("Admin123!"));
                adminUser.setEnabled(true);
                adminUser.setMustChangePassword(true);
                adminUser.setRoles(Set.of(admin));
                usuarioRepository.save(adminUser);
            }
        };
    }

    private void migrateLegacyUsernames(UsuarioRepository usuarioRepository) {
        List<Usuario> usuarios = new ArrayList<>(usuarioRepository.findAll());
        usuarios.sort(Comparator.comparing(Usuario::getIdUsuario));
        Set<String> occupied = new HashSet<>();
        for (Usuario usuario : usuarios) {
            String current = usuario.getUsername();
            if (current != null && !current.contains("@")) {
                occupied.add(current.toLowerCase(Locale.ROOT));
            }
        }

        for (Usuario usuario : usuarios) {
            String current = usuario.getUsername();
            if (current == null || !current.contains("@")) continue;
            String base = current.substring(0, current.indexOf('@'))
                    .toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9._-]", "_")
                    .replaceAll("^[._-]+|[._-]+$", "");
            if (base.isBlank()) base = "usuario" + usuario.getIdUsuario();
            base = base.substring(0, Math.min(base.length(), 50));

            String candidate = base;
            int suffix = 2;
            while (occupied.contains(candidate)) {
                String ending = Integer.toString(suffix++);
                candidate = base.substring(0, Math.min(base.length(), 50 - ending.length())) + ending;
            }
            usuario.setUsername(candidate);
            usuarioRepository.save(usuario);
            occupied.add(candidate);
        }
    }

    private Map<String, Permiso> ensurePermisos(PermisoRepository permisoRepository) {
        List<Permiso> definidos = List.of(
                new Permiso("PERSONAS_READ", "Ver personas"),
                new Permiso("PERSONAS_WRITE", "Crear y editar personas"),
                new Permiso("PERSONAS_DELETE", "Eliminar personas"),
                new Permiso("USUARIOS_READ", "Ver usuarios"),
                new Permiso("USUARIOS_WRITE", "Administrar usuarios"),
                new Permiso("ROLES_READ", "Ver roles/permisos"),
                new Permiso("ROLES_WRITE", "Administrar roles/permisos")
        );
        for (Permiso p : definidos) {
            Permiso existente = permisoRepository.findByCodigo(p.getCodigo()).orElse(null);
            if (existente == null) {
                permisoRepository.save(p);
            } else if (!Objects.equals(existente.getDescripcion(), p.getDescripcion())) {
                existente.setDescripcion(p.getDescripcion());
                permisoRepository.save(existente);
            }
        }
        return permisoRepository.findAll().stream()
                .collect(Collectors.toMap(Permiso::getCodigo, Function.identity()));
    }

    private Rol ensureRol(RolRepository rolRepository, String codigo, String nombre, String descripcion, Set<Permiso> permisos) {
        Rol rol = rolRepository.findByCodigo(codigo).orElseGet(() -> rolRepository.save(new Rol(codigo, nombre, descripcion)));
        rol.setNombre(nombre);
        rol.setDescripcion(descripcion);
        rol.setPermisos(permisos);
        return rolRepository.save(rol);
    }
}
