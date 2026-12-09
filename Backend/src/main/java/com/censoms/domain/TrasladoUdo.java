package com.censoms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "traslados_udo")
public class TrasladoUdo {

    public enum Estado {
        PENDIENTE,
        ACEPTADO,
        RECHAZADO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_traslado")
    private Long idTraslado;

    @Column(name = "id_legajo", nullable = false)
    private Long idLegajo;

    @Column(name = "id_persona", nullable = false)
    private Long idPersona;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_udo_origen", nullable = false)
    private UdoPresupuestaria udoOrigen;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_udo_destino", nullable = false)
    private UdoPresupuestaria udoDestino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "solicitado_por", nullable = false)
    private String solicitadoPor;

    @Column(name = "resuelto_por")
    private String resueltoPor;

    @CreationTimestamp
    @Column(name = "solicitado_at", nullable = false, updatable = false)
    private LocalDateTime solicitadoAt;

    @Column(name = "resuelto_at")
    private LocalDateTime resueltoAt;

    public Long getIdTraslado() {
        return idTraslado;
    }

    public Long getIdLegajo() {
        return idLegajo;
    }

    public void setIdLegajo(Long idLegajo) {
        this.idLegajo = idLegajo;
    }

    public Long getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(Long idPersona) {
        this.idPersona = idPersona;
    }

    public UdoPresupuestaria getUdoOrigen() {
        return udoOrigen;
    }

    public void setUdoOrigen(UdoPresupuestaria udoOrigen) {
        this.udoOrigen = udoOrigen;
    }

    public UdoPresupuestaria getUdoDestino() {
        return udoDestino;
    }

    public void setUdoDestino(UdoPresupuestaria udoDestino) {
        this.udoDestino = udoDestino;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getSolicitadoPor() {
        return solicitadoPor;
    }

    public void setSolicitadoPor(String solicitadoPor) {
        this.solicitadoPor = solicitadoPor;
    }

    public String getResueltoPor() {
        return resueltoPor;
    }

    public void setResueltoPor(String resueltoPor) {
        this.resueltoPor = resueltoPor;
    }

    public LocalDateTime getSolicitadoAt() {
        return solicitadoAt;
    }

    public LocalDateTime getResueltoAt() {
        return resueltoAt;
    }

    public void setResueltoAt(LocalDateTime resueltoAt) {
        this.resueltoAt = resueltoAt;
    }
}
