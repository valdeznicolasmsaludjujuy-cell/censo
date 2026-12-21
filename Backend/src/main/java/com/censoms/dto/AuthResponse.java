package com.censoms.dto;

import java.util.Set;

public class AuthResponse {
    private String token;
    private String refreshToken;
    private String tokenType = "Bearer";
    private String username;
    private String apellidoNombre;
    private boolean mustChangePassword;
    private Set<String> roles;
    private Set<String> permisos;
    private Long idUdo;
    private String udoDescripcion;
    private boolean todasUdos;

    public AuthResponse(
            String token,
            String refreshToken,
            String username,
            String apellidoNombre,
            boolean mustChangePassword,
            Set<String> roles,
            Set<String> permisos,
            Long idUdo,
            String udoDescripcion,
            boolean todasUdos) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.username = username;
        this.apellidoNombre = apellidoNombre;
        this.mustChangePassword = mustChangePassword;
        this.roles = roles;
        this.permisos = permisos;
        this.idUdo = idUdo;
        this.udoDescripcion = udoDescripcion;
        this.todasUdos = todasUdos;
    }

    public String getToken() { return token; }
    public String getRefreshToken() { return refreshToken; }
    public String getTokenType() { return tokenType; }
    public String getUsername() { return username; }
    public String getApellidoNombre() { return apellidoNombre; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public Set<String> getRoles() { return roles; }
    public Set<String> getPermisos() { return permisos; }
    public Long getIdUdo() { return idUdo; }
    public String getUdoDescripcion() { return udoDescripcion; }
    public boolean isTodasUdos() { return todasUdos; }
}
