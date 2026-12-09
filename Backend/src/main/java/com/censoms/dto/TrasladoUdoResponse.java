package com.censoms.dto;

import java.time.LocalDateTime;

public record TrasladoUdoResponse(
        Long idTraslado,
        Long idLegajo,
        Long idPersona,
        String apellidoNombre,
        String dni,
        Long idUdoAnterior,
        String udoAnterior,
        Long idUdoActual,
        String udoActual,
        String estado,
        LocalDateTime solicitadoAt) {
}
