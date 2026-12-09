package com.censoms.security;

import com.censoms.domain.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public class SecurityUser implements UserDetails {

    private final Usuario usuario;
    private final Set<GrantedAuthority> authorities;

    public SecurityUser(Usuario usuario) {
        this.usuario = usuario;
        Set<GrantedAuthority> auths = new LinkedHashSet<>();
        usuario.getRoles().forEach(rol -> {
            auths.add(new SimpleGrantedAuthority("ROLE_" + rol.getCodigo()));
            rol.getPermisos().forEach(p -> auths.add(new SimpleGrantedAuthority(p.getCodigo())));
        });
        this.authorities = auths;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return usuario.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return usuario.getUsername();
    }

    @Override
    public boolean isEnabled() {
        return usuario.isEnabled();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}
