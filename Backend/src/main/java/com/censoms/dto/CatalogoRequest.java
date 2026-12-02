package com.censoms.dto;

import jakarta.validation.constraints.NotBlank;

public class CatalogoRequest {
    @NotBlank
    private String descripcion;
    private boolean estado = true;

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
