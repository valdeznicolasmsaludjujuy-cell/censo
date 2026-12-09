package com.censoms.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.AssertTrue;

public record TrasladoUdoRequest(
        @NotNull(message = "La UDO de destino es obligatoria")
        @Positive(message = "La UDO de destino no es válida")
        Long idUdoDestino,
        @NotNull(message = "El legajo debe estar marcado como afectado")
        @AssertTrue(message = "El legajo debe estar marcado como afectado")
        Boolean afectado) {
}
