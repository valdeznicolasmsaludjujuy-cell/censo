package com.censoms.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.OneToMany;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Table(name = "legajo")
public class Legajo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_legajo")
    private Long idLegajo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_sector")
    private Sector sector;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_relacion_laboral")
    private RelacionLaboral relacionLaboral;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_agrupamiento")
    private Agrupamiento agrupamiento;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_funcion")
    private Funcion funcion;

    @Column(name = "adic_mayor_horario", precision = 12, scale = 2)
    private BigDecimal adicMayorHorario;

    @Column(name = "adic_por_jefatura", precision = 12, scale = 2)
    private BigDecimal adicPorJefatura;

    @OneToMany(mappedBy = "legajo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<LegajoAdicional> adicionales = new ArrayList<>();

    @Column(nullable = false)
    private boolean afectado = false;

    @Column(name = "fecha_desde", nullable = false)
    private LocalDate fechaDesde = LocalDate.now();

    @Column(name = "fecha_hasta")
    private LocalDate fechaHasta;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "dependencia")
    private String dependencia;

    @Column(nullable = false)
    private boolean controlado = false;

    @Column(name = "controlado_at")
    private LocalDateTime controladoAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_dependencia")
    private Dependencia dependenciaRef;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_udo")
    private UdoPresupuestaria udo;

    @Transient
    private UdoPresupuestaria udoAnterior;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_secretaria")
    private Secretaria secretaria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_direccion")
    private Direccion direccion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_unidad")
    private UnidadOrganizativa unidad;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_titulo")
    private Titulo titulo;

    @PrePersist
    void completarFechas() {
        if (fechaDesde == null) {
            fechaDesde = LocalDate.now();
        }
    }

    public Long getIdLegajo() {
        return idLegajo;
    }

    public Persona getPersona() {
        return persona;
    }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    public RelacionLaboral getRelacionLaboral() {
        return relacionLaboral;
    }

    public void setRelacionLaboral(RelacionLaboral relacionLaboral) {
        this.relacionLaboral = relacionLaboral;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Agrupamiento getAgrupamiento() {
        return agrupamiento;
    }

    public void setAgrupamiento(Agrupamiento agrupamiento) {
        this.agrupamiento = agrupamiento;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public void setFuncion(Funcion funcion) {
        this.funcion = funcion;
    }

    public BigDecimal getAdicMayorHorario() {
        return adicMayorHorario;
    }

    public void setAdicMayorHorario(BigDecimal adicMayorHorario) {
        this.adicMayorHorario = adicMayorHorario;
    }

    public BigDecimal getAdicPorJefatura() {
        return adicPorJefatura;
    }

    public void setAdicPorJefatura(BigDecimal adicPorJefatura) {
        this.adicPorJefatura = adicPorJefatura;
    }

    public List<LegajoAdicional> getAdicionales() {
        return adicionales;
    }

    public void setAdicionales(List<LegajoAdicional> adicionales) {
        this.adicionales.clear();
        if (adicionales != null) {
            this.adicionales.addAll(adicionales);
        }
    }

    public boolean isAfectado() {
        return afectado;
    }

    public void setAfectado(boolean afectado) {
        this.afectado = afectado;
    }

    public LocalDate getFechaDesde() {
        return fechaDesde;
    }

    public void setFechaDesde(LocalDate fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    public LocalDate getFechaHasta() {
        return fechaHasta;
    }

    public void setFechaHasta(LocalDate fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getDependencia() {
        return dependencia;
    }

    public void setDependencia(String dependencia) {
        this.dependencia = dependencia;
    }

    public boolean isControlado() {
        return controlado;
    }

    public void setControlado(boolean controlado) {
        this.controlado = controlado;
    }

    public LocalDateTime getControladoAt() {
        return controladoAt;
    }

    public void setControladoAt(LocalDateTime controladoAt) {
        this.controladoAt = controladoAt;
    }

    public Dependencia getDependenciaRef() {
        return dependenciaRef;
    }

    public void setDependenciaRef(Dependencia dependenciaRef) {
        this.dependenciaRef = dependenciaRef;
    }

    public UdoPresupuestaria getUdo() {
        return udo;
    }

    public void setUdo(UdoPresupuestaria udo) {
        this.udo = udo;
    }

    public UdoPresupuestaria getUdoAnterior() {
        return udoAnterior;
    }

    public void setUdoAnterior(UdoPresupuestaria udoAnterior) {
        this.udoAnterior = udoAnterior;
    }

    public Secretaria getSecretaria() {
        return secretaria;
    }

    public void setSecretaria(Secretaria secretaria) {
        this.secretaria = secretaria;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }

    public UnidadOrganizativa getUnidad() {
        return unidad;
    }

    public void setUnidad(UnidadOrganizativa unidad) {
        this.unidad = unidad;
    }

    public Titulo getTitulo() {
        return titulo;
    }

    public void setTitulo(Titulo titulo) {
        this.titulo = titulo;
    }
}
