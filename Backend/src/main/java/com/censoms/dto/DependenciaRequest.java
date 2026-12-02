package com.censoms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DependenciaRequest {
    private String codigo;
    @NotBlank
    private String descripcion;
    @NotNull
    private Long idUdo;
    private boolean estado = true;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Long getIdUdo() { return idUdo; }
    public void setIdUdo(Long idUdo) { this.idUdo = idUdo; }
    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
