package com.censoms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

public class PersonaRequest {

    @NotBlank(message = "El apellido y nombre es obligatorio")
    @Size(max = 255, message = "El apellido y nombre no puede superar 255 caracteres")
    private String apellidoNombre;

    @Pattern(regexp = "^[0-9]{7,8}$", message = "El DNI debe tener 7 u 8 dígitos")
    private String dni;

    @Pattern(regexp = "^[0-9]{11}$", message = "El CUIL debe tener 11 dígitos")
    private String cuil;

    @Size(max = 20, message = "El sexo no puede superar 20 caracteres")
    private String sexo;

    private LocalDate fechaNacimiento;

    @Size(max = 255, message = "El título no puede superar 255 caracteres")
    private String titulo;

    @Valid
    private LegajoRequest legajo;

    @Valid
    private NovedadRequest novedad;

    @Valid
    private List<@Valid NovedadRequest> novedades;

    public String getApellidoNombre() {
        return apellidoNombre;
    }

    public void setApellidoNombre(String apellidoNombre) {
        this.apellidoNombre = apellidoNombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getCuil() {
        return cuil;
    }

    public void setCuil(String cuil) {
        this.cuil = cuil;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LegajoRequest getLegajo() {
        return legajo;
    }

    public void setLegajo(LegajoRequest legajo) {
        this.legajo = legajo;
    }

    public NovedadRequest getNovedad() {
        return novedad;
    }

    public void setNovedad(NovedadRequest novedad) {
        this.novedad = novedad;
    }

    public List<NovedadRequest> getNovedades() {
        return novedades;
    }

    public void setNovedades(List<NovedadRequest> novedades) {
        this.novedades = novedades;
    }
}
