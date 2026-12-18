package com.censoms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class TipoAdicionalRequest {

    @NotNull(message = "El adicional es obligatorio")
    @Positive(message = "El adicional no es válido")
    private Long idAdicional;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 255, message = "La descripción no puede superar 255 caracteres")
    private String descripcion;

    private boolean estado = true;

    public Long getIdAdicional() { return idAdicional; }
    public void setIdAdicional(Long idAdicional) { this.idAdicional = idAdicional; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
