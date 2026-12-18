package com.censoms.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(
        name = "legajo_adicional_catalogo",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_legajo_adicional_catalogo",
                columnNames = {"id_legajo", "id_adicional"}))
public class LegajoAdicional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_legajo", nullable = false)
    private Legajo legajo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_adicional", nullable = false)
    private Adicional adicional;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_tipo_adicional")
    private TipoAdicional tipoAdicional;

    public Long getId() { return id; }
    public Legajo getLegajo() { return legajo; }
    public void setLegajo(Legajo legajo) { this.legajo = legajo; }
    public Adicional getAdicional() { return adicional; }
    public void setAdicional(Adicional adicional) { this.adicional = adicional; }
    public TipoAdicional getTipoAdicional() { return tipoAdicional; }
    public void setTipoAdicional(TipoAdicional tipoAdicional) { this.tipoAdicional = tipoAdicional; }
}
