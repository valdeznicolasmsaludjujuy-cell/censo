package com.censoms.dto;

import java.time.LocalDate;
import java.util.List;

public class LegajoRequest {

    private Long idUdo;
    private Long idSecretaria;
    private Long idDireccion;
    private Long idUnidad;
    private Long idSector;
    private Long idRelacionLaboral;
    private Long idCategoria;
    private Long idAgrupamiento;
    private Long idFuncion;
    private Long idDependencia;
    private Long idTitulo;
    private Boolean afectado;
    private Boolean controlado;
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private List<LegajoAdicionalRequest> adicionales;

    public Long getIdUdo() { return idUdo; }
    public void setIdUdo(Long idUdo) { this.idUdo = idUdo; }
    public Long getIdSecretaria() { return idSecretaria; }
    public void setIdSecretaria(Long idSecretaria) { this.idSecretaria = idSecretaria; }
    public Long getIdDireccion() { return idDireccion; }
    public void setIdDireccion(Long idDireccion) { this.idDireccion = idDireccion; }
    public Long getIdUnidad() { return idUnidad; }
    public void setIdUnidad(Long idUnidad) { this.idUnidad = idUnidad; }
    public Long getIdSector() { return idSector; }
    public void setIdSector(Long idSector) { this.idSector = idSector; }
    public Long getIdRelacionLaboral() { return idRelacionLaboral; }
    public void setIdRelacionLaboral(Long idRelacionLaboral) { this.idRelacionLaboral = idRelacionLaboral; }
    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }
    public Long getIdAgrupamiento() { return idAgrupamiento; }
    public void setIdAgrupamiento(Long idAgrupamiento) { this.idAgrupamiento = idAgrupamiento; }
    public Long getIdFuncion() { return idFuncion; }
    public void setIdFuncion(Long idFuncion) { this.idFuncion = idFuncion; }
    public Long getIdDependencia() { return idDependencia; }
    public void setIdDependencia(Long idDependencia) { this.idDependencia = idDependencia; }
    public Long getIdTitulo() { return idTitulo; }
    public void setIdTitulo(Long idTitulo) { this.idTitulo = idTitulo; }
    public Boolean getAfectado() { return afectado; }
    public void setAfectado(Boolean afectado) { this.afectado = afectado; }
    public Boolean getControlado() { return controlado; }
    public void setControlado(Boolean controlado) { this.controlado = controlado; }
    public LocalDate getFechaDesde() { return fechaDesde; }
    public void setFechaDesde(LocalDate fechaDesde) { this.fechaDesde = fechaDesde; }
    public LocalDate getFechaHasta() { return fechaHasta; }
    public void setFechaHasta(LocalDate fechaHasta) { this.fechaHasta = fechaHasta; }
    public List<LegajoAdicionalRequest> getAdicionales() { return adicionales; }
    public void setAdicionales(List<LegajoAdicionalRequest> adicionales) { this.adicionales = adicionales; }

    public boolean hasValues() {
        return idUdo != null || idSecretaria != null || idDireccion != null || idUnidad != null
                || idSector != null || idRelacionLaboral != null || idCategoria != null
                || idAgrupamiento != null || idFuncion != null || idDependencia != null
                || idTitulo != null || Boolean.TRUE.equals(afectado) || controlado != null
                || fechaDesde != null || fechaHasta != null
                || (adicionales != null && !adicionales.isEmpty());
    }
}
