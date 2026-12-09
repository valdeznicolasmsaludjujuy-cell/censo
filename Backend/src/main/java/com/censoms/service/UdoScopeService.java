package com.censoms.service;

import com.censoms.domain.Usuario;
import com.censoms.repository.LegajoRepository;
import com.censoms.repository.UsuarioRepository;
import com.censoms.security.SecurityUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UdoScopeService {

    private final UsuarioRepository usuarioRepository;
    private final LegajoRepository legajoRepository;

    public UdoScopeService(UsuarioRepository usuarioRepository, LegajoRepository legajoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.legajoRepository = legajoRepository;
    }

    public Scope currentScope() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("No se pudo determinar el alcance de UDO del usuario");
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()))) {
            return Scope.allUdos();
        }

        Usuario usuario;
        if (authentication.getPrincipal() instanceof SecurityUser securityUser) {
            usuario = securityUser.getUsuario();
        } else {
            usuario = usuarioRepository.findByUsername(authentication.getName().toLowerCase().trim())
                    .orElseThrow(() -> new AccessDeniedException(
                            "No se pudo determinar el alcance de UDO del usuario"));
        }
        if (usuario.getRoles().stream().anyMatch(rol -> "ADMIN".equals(rol.getCodigo()))
                || usuario.isTodasUdos()) {
            return Scope.allUdos();
        }
        return new Scope(false, usuario.getUdo() == null ? null : usuario.getUdo().getIdUdo());
    }

    public boolean canAccessUdo(Long idUdo) {
        return currentScope().allows(idUdo);
    }

    public boolean canAccessPerson(Long idPersona) {
        Scope scope = currentScope();
        if (scope.all()) return true;
        if (scope.idUdo() == null) return false;
        return legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(idPersona)
                .map(legajo -> legajo.getUdo() != null
                        && scope.allows(legajo.getUdo().getIdUdo()))
                .orElse(false);
    }

    public void requireUdo(Long idUdo) {
        if (!canAccessUdo(idUdo)) {
            throw new AccessDeniedException("No tenés acceso a la UDO solicitada");
        }
    }

    public void requirePerson(Long idPersona) {
        if (!canAccessPerson(idPersona)) {
            throw new AccessDeniedException("No tenés acceso a los datos de esta persona");
        }
    }

    public record Scope(boolean all, Long idUdo) {
        public static Scope allUdos() {
            return new Scope(true, null);
        }

        public boolean allows(Long targetUdo) {
            return all || (idUdo != null && idUdo.equals(targetUdo));
        }
    }
}
