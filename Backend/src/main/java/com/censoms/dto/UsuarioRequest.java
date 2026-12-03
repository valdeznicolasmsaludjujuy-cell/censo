package com.censoms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class UsuarioRequest {
    @NotBlank @Email
    private String email;
    @NotBlank
    private String apellidoNombre;
    @Size(min = 8, max = 128)
    private String password; // requerido en alta, opcional en edición
    private boolean enabled = true;
    private boolean mustChangePassword = true;
    private Long idUdo;
    private boolean todasUdos;
    @NotEmpty
    private Set<String> roles;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getApellidoNombre() { return apellidoNombre; }
    public void setApellidoNombre(String apellidoNombre) { this.apellidoNombre = apellidoNombre; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }
    public Long getIdUdo() { return idUdo; }
    public void setIdUdo(Long idUdo) { this.idUdo = idUdo; }
    public boolean isTodasUdos() { return todasUdos; }
    public void setTodasUdos(boolean todasUdos) { this.todasUdos = todasUdos; }
    public Set<String> getRoles() { return roles; }
    public void setRoles(Set<String> roles) { this.roles = roles; }
}
