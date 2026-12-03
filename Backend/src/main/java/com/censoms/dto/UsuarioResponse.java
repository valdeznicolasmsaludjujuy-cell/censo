package com.censoms.dto;

import java.util.Set;

public class UsuarioResponse {
    private Long idUsuario;
    private String email;
    private String apellidoNombre;
    private boolean enabled;
    private boolean mustChangePassword;
    private Long idUdo;
    private String udoDescripcion;
    private boolean todasUdos;
    private Set<String> roles;

    public UsuarioResponse(
            Long idUsuario,
            String email,
            String apellidoNombre,
            boolean enabled,
            boolean mustChangePassword,
            Long idUdo,
            String udoDescripcion,
            boolean todasUdos,
            Set<String> roles) {
        this.idUsuario = idUsuario;
        this.email = email;
        this.apellidoNombre = apellidoNombre;
        this.enabled = enabled;
        this.mustChangePassword = mustChangePassword;
        this.idUdo = idUdo;
        this.udoDescripcion = udoDescripcion;
        this.todasUdos = todasUdos;
        this.roles = roles;
    }

    public Long getIdUsuario() { return idUsuario; }
    public String getEmail() { return email; }
    public String getApellidoNombre() { return apellidoNombre; }
    public boolean isEnabled() { return enabled; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public Long getIdUdo() { return idUdo; }
    public String getUdoDescripcion() { return udoDescripcion; }
    public boolean isTodasUdos() { return todasUdos; }
    public Set<String> getRoles() { return roles; }
}
