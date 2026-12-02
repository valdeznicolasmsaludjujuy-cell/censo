package com.censoms.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public class NovedadRequest {

    @Positive(message = "El identificador de la novedad no es válido")
    private Long idNovedad;

    @NotNull(message = "El tipo de novedad es obligatorio")
    @Positive(message = "El tipo de novedad no es válido")
    private Long idTipoNovedad;

    @NotNull(message = "La fecha desde es obligatoria")
    private LocalDate fechaDesde;

    @NotNull(message = "La fecha hasta es obligatoria")
    private LocalDate fechaHasta;

    private String observaciones;

    public Long getIdNovedad() { return idNovedad; }
    public void setIdNovedad(Long idNovedad) { this.idNovedad = idNovedad; }
    public Long getIdTipoNovedad() { return idTipoNovedad; }
    public void setIdTipoNovedad(Long idTipoNovedad) { this.idTipoNovedad = idTipoNovedad; }
    public LocalDate getFechaDesde() { return fechaDesde; }
    public void setFechaDesde(LocalDate fechaDesde) { this.fechaDesde = fechaDesde; }
    public LocalDate getFechaHasta() { return fechaHasta; }
    public void setFechaHasta(LocalDate fechaHasta) { this.fechaHasta = fechaHasta; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
