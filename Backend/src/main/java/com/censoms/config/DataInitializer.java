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

            if (!usuarioRepository.existsByEmail("admin@censo.local")) {
                Usuario adminUser = new Usuario();
                adminUser.setEmail("admin@censo.local");
                adminUser.setApellidoNombre("Administrador");
                adminUser.setPasswordHash(passwordEncoder.encode("Admin123!"));
                adminUser.setEnabled(true);
                adminUser.setMustChangePassword(true);
                adminUser.setRoles(Set.of(admin));
                usuarioRepository.save(adminUser);
            }
        };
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
