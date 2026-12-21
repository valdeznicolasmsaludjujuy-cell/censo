package com.censoms.dto;

import jakarta.validation.constraints.NotNull;

public class ControladoRequest {

    @NotNull(message = "El estado de controlado es obligatorio")
    private Boolean controlado;

    public Boolean getControlado() {
        return controlado;
    }

    public void setControlado(Boolean controlado) {
        this.controlado = controlado;
    }
}
