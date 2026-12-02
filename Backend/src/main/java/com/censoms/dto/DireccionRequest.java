package com.censoms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DireccionRequest {
    @NotNull
    private Long idSecretaria;
    @NotBlank
    private String nombre;
    private boolean estado = true;

    public Long getIdSecretaria() { return idSecretaria; }
    public void setIdSecretaria(Long idSecretaria) { this.idSecretaria = idSecretaria; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
