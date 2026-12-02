package com.censoms.dto;

import java.util.Set;

public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private String email;
    private String apellidoNombre;
    private boolean mustChangePassword;
    private Set<String> roles;
    private Set<String> permisos;

    public AuthResponse(String token, String email, String apellidoNombre, boolean mustChangePassword, Set<String> roles, Set<String> permisos) {
        this.token = token;
        this.email = email;
        this.apellidoNombre = apellidoNombre;
        this.mustChangePassword = mustChangePassword;
        this.roles = roles;
        this.permisos = permisos;
    }

    public String getToken() { return token; }
    public String getTokenType() { return tokenType; }
    public String getEmail() { return email; }
    public String getApellidoNombre() { return apellidoNombre; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public Set<String> getRoles() { return roles; }
    public Set<String> getPermisos() { return permisos; }
}
