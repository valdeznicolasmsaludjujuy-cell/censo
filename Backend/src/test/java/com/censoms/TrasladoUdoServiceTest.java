package com.censoms;

import com.censoms.domain.Legajo;
import com.censoms.domain.Persona;
import com.censoms.domain.TrasladoUdo;
import com.censoms.domain.UdoPresupuestaria;
import com.censoms.repository.LegajoRepository;
import com.censoms.repository.TrasladoUdoRepository;
import com.censoms.repository.UdoPresupuestariaRepository;
import com.censoms.service.HistorialLaboralService;
import com.censoms.service.TrasladoUdoService;
import com.censoms.service.UdoScopeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrasladoUdoServiceTest {

    @Mock
    private TrasladoUdoRepository trasladoRepository;

    @Mock
    private LegajoRepository legajoRepository;

    @Mock
    private UdoPresupuestariaRepository udoRepository;

    @Mock
    private UdoScopeService udoScopeService;

    @Mock
    private HistorialLaboralService historialLaboralService;

    @InjectMocks
    private TrasladoUdoService service;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void aceptarActualizaUdoYRegistraElCambio() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        "destino@censo.test", "n/a", AuthorityUtils.NO_AUTHORITIES));
        UdoPresupuestaria origen = udo(10L, "ORIGEN");
        UdoPresupuestaria destino = udo(20L, "DESTINO");
        when(destino.isEstado()).thenReturn(true);
        Legajo legajo = legajo(origen);
        TrasladoUdo traslado = traslado(origen, destino);
        when(trasladoRepository.findById(5L)).thenReturn(Optional.of(traslado));
        when(legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(3L))
                .thenReturn(Optional.of(legajo));
        when(trasladoRepository.save(any(TrasladoUdo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.resolver(5L, true);

        verify(udoScopeService).requireUdo(20L);
        verify(legajo).setUdo(destino);
        verify(legajo).setSecretaria(null);
        verify(legajo).setDireccion(null);
        verify(legajo).setUnidad(null);
        verify(legajo).setSector(null);
        verify(legajo).setDependenciaRef(null);
        verify(historialLaboralService).registrarCambioUdo(legajo, origen, true);
        verify(traslado).setEstado(TrasladoUdo.Estado.ACEPTADO);
    }

    @Test
    void rechazarNoMueveElLegajoDeLaUdoAnterior() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        "destino@censo.test", "n/a", AuthorityUtils.NO_AUTHORITIES));
        UdoPresupuestaria origen = udo(10L, "ORIGEN");
        UdoPresupuestaria destino = udo(20L, "DESTINO");
        Legajo legajo = legajo(origen);
        TrasladoUdo traslado = traslado(origen, destino);
        when(trasladoRepository.findById(5L)).thenReturn(Optional.of(traslado));
        when(legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(3L))
                .thenReturn(Optional.of(legajo));
        when(trasladoRepository.save(any(TrasladoUdo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.resolver(5L, false);

        verify(udoScopeService).requireUdo(20L);
        verify(legajo, never()).setUdo(any());
        verify(historialLaboralService, never()).registrarCambioUdo(any(), any(), anyBoolean());
        verify(traslado).setEstado(TrasladoUdo.Estado.RECHAZADO);
    }

    private TrasladoUdo traslado(UdoPresupuestaria origen, UdoPresupuestaria destino) {
        TrasladoUdo traslado = mock(TrasladoUdo.class);
        when(traslado.getIdLegajo()).thenReturn(7L);
        when(traslado.getIdPersona()).thenReturn(3L);
        when(traslado.getUdoOrigen()).thenReturn(origen);
        when(traslado.getUdoDestino()).thenReturn(destino);
        when(traslado.getEstado()).thenReturn(TrasladoUdo.Estado.PENDIENTE);
        when(traslado.getIdTraslado()).thenReturn(5L);
        when(traslado.getSolicitadoAt()).thenReturn(null);
        return traslado;
    }

    private Legajo legajo(UdoPresupuestaria udo) {
        Legajo legajo = mock(Legajo.class);
        Persona persona = mock(Persona.class);
        when(legajo.getIdLegajo()).thenReturn(7L);
        when(legajo.getUdo()).thenReturn(udo);
        when(legajo.getPersona()).thenReturn(persona);
        when(persona.getApellidoNombre()).thenReturn("Persona Test");
        when(persona.getDni()).thenReturn("12345678");
        return legajo;
    }

    private UdoPresupuestaria udo(Long id, String codigo) {
        UdoPresupuestaria udo = mock(UdoPresupuestaria.class);
        when(udo.getIdUdo()).thenReturn(id);
        when(udo.getCodigo()).thenReturn(codigo);
        when(udo.getDescripcion()).thenReturn("Descripción " + codigo);
        return udo;
    }
}
