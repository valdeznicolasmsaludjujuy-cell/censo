package com.censoms.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class TipoUnidadConverter implements AttributeConverter<TipoUnidad, String> {

    @Override
    public String convertToDatabaseColumn(TipoUnidad attribute) {
        return attribute == null ? null : attribute.getValor();
    }

    @Override
    public TipoUnidad convertToEntityAttribute(String dbData) {
        return dbData == null ? null : TipoUnidad.desdeValor(dbData);
    }
}
