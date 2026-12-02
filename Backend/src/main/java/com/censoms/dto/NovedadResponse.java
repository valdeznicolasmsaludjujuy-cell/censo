package com.censoms.dto;

import java.time.LocalDate;

public record NovedadResponse(
        Long idNovedad,
        Long idTipoNovedad,
        String tipoNovedad,
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        Integer dias,
        String observaciones) {
}
