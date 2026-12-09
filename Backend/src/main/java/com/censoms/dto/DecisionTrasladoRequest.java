package com.censoms.dto;

import jakarta.validation.constraints.NotNull;

public record DecisionTrasladoRequest(
        @NotNull(message = "La decisión de verificación es obligatoria")
        Boolean aceptado) {
}
