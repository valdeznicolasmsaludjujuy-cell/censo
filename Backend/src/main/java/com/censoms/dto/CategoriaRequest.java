package com.censoms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CategoriaRequest {
    @NotNull
    private Long idEscalafon;
    @NotBlank
    private String descripcion;
    private boolean estado = true;

    public Long getIdEscalafon() { return idEscalafon; }
    public void setIdEscalafon(Long idEscalafon) { this.idEscalafon = idEscalafon; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
