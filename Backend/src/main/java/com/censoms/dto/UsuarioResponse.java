package com.censoms.dto;

import java.util.Set;

public class UsuarioResponse {
    private Long idUsuario;
    private String email;
    private String apellidoNombre;
    private boolean enabled;
    private boolean mustChangePassword;
    private Set<String> roles;

    public UsuarioResponse(Long idUsuario, String email, String apellidoNombre, boolean enabled, boolean mustChangePassword, Set<String> roles) {
        this.idUsuario = idUsuario;
        this.email = email;
        this.apellidoNombre = apellidoNombre;
        this.enabled = enabled;
        this.mustChangePassword = mustChangePassword;
        this.roles = roles;
    }

    public Long getIdUsuario() { return idUsuario; }
    public String getEmail() { return email; }
    public String getApellidoNombre() { return apellidoNombre; }
    public boolean isEnabled() { return enabled; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public Set<String> getRoles() { return roles; }
}
