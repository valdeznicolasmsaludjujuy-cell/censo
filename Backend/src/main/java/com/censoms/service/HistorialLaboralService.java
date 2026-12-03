package com.censoms.service;

import com.censoms.domain.HistorialLaboral;
import com.censoms.domain.Legajo;
import com.censoms.domain.UdoPresupuestaria;
import com.censoms.repository.HistorialLaboralRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class HistorialLaboralService {

    private final HistorialLaboralRepository repository;
    private final ObjectMapper objectMapper;

    public HistorialLaboralService(
            HistorialLaboralRepository repository,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void registrarCambioUdo(Legajo legajo, UdoPresupuestaria udoAnterior, boolean afectadoAnterior) {
        UdoPresupuestaria udoNueva = legajo.getUdo();
        boolean cambioUdo = !Objects.equals(idUdo(udoAnterior), idUdo(udoNueva));
        boolean cambioAfectado = afectadoAnterior != legajo.isAfectado();
        if (!cambioUdo && !cambioAfectado) return;

        HistorialLaboral historial = new HistorialLaboral();
        historial.setLegajo(legajo);
        historial.setMovimiento(movimiento(cambioUdo, legajo.isAfectado()));
        historial.setDatosAnteriores(serializar(datos(legajo, udoAnterior, afectadoAnterior)));
        historial.setDatosNuevos(serializar(datos(legajo, udoNueva, legajo.isAfectado())));
        historial.setObservaciones(observaciones(udoAnterior, udoNueva, legajo.isAfectado()));
        repository.save(historial);
    }

    @Transactional
    public void eliminarPorPersona(Long idPersona) {
        repository.deleteByLegajo_Persona_IdPersona(idPersona);
    }

    private Map<String, Object> datos(Legajo legajo, UdoPresupuestaria udo, boolean afectado) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("idPersona", legajo.getPersona().getIdPersona());
        datos.put("idLegajo", legajo.getIdLegajo());
        datos.put("idUdo", idUdo(udo));
        datos.put("udoCodigo", udo == null ? null : udo.getCodigo());
        datos.put("udoDescripcion", udo == null ? null : udo.getDescripcion());
        datos.put("afectado", afectado);
        return datos;
    }

    private String serializar(Map<String, Object> datos) {
        try {
            return objectMapper.writeValueAsString(datos);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("No se pudo registrar el historial laboral", exception);
        }
    }

    private String movimiento(boolean cambioUdo, boolean afectado) {
        if (cambioUdo && afectado) return "CAMBIO_UDO_AFECTADO";
        if (cambioUdo) return "CAMBIO_UDO";
        return afectado ? "MARCADO_AFECTADO" : "DESMARCADO_AFECTADO";
    }

    private String observaciones(UdoPresupuestaria anterior, UdoPresupuestaria nueva, boolean afectado) {
        String desde = anterior == null ? "sin UDO" : anterior.getCodigo() + " - " + anterior.getDescripcion();
        String hasta = nueva == null ? "sin UDO" : nueva.getCodigo() + " - " + nueva.getDescripcion();
        if (Objects.equals(idUdo(anterior), idUdo(nueva))) {
            return afectado ? "Registro marcado como afectado" : "Se quitó la marca de afectado";
        }
        return "Cambio de UDO de " + desde + " a " + hasta
                + (afectado ? " (registro afectado)" : "");
    }

    private Long idUdo(UdoPresupuestaria udo) {
        return udo == null ? null : udo.getIdUdo();
    }
}
