package com.censoms.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class LegajoAdicionalRequest {

    @NotNull(message = "El adicional es obligatorio")
    @Positive(message = "El adicional no es válido")
    private Long idAdicional;

    @Positive(message = "El tipo de adicional no es válido")
    private Long idTipoAdicional;

    public Long getIdAdicional() { return idAdicional; }
    public void setIdAdicional(Long idAdicional) { this.idAdicional = idAdicional; }
    public Long getIdTipoAdicional() { return idTipoAdicional; }
    public void setIdTipoAdicional(Long idTipoAdicional) { this.idTipoAdicional = idTipoAdicional; }
}
