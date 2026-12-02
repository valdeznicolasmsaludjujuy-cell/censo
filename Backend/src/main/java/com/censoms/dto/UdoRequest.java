package com.censoms.dto;

import jakarta.validation.constraints.NotBlank;

public class UdoRequest {
    @NotBlank
    private String codigo;
    @NotBlank
    private String descripcion;
    private boolean estado = true;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
