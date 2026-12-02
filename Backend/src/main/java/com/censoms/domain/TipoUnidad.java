package com.censoms.domain;

public enum TipoUnidad {

    SUBDIRECCION("SUBDIRECCION"),
    COORDINACION("COORDINACION"),
    UNIDAD("UNIDAD"),
    INSTITUTO("Instituto");

    private final String valor;

    TipoUnidad(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static TipoUnidad desdeValor(String valor) {
        for (TipoUnidad tipo : values()) {
            if (tipo.valor.equals(valor)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de unidad inválido: " + valor);
    }
}
