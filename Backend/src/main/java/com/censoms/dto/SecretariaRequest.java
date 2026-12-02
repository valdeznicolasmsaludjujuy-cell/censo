package com.censoms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SecretariaRequest {
    @NotNull
    private Long idUdo;
    @NotBlank
    private String nombre;
    private boolean estado = true;

    public Long getIdUdo() { return idUdo; }
    public void setIdUdo(Long idUdo) { this.idUdo = idUdo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
