package com.censoms;

import com.censoms.domain.Legajo;
import com.censoms.domain.UdoPresupuestaria;
import com.censoms.domain.Usuario;
import com.censoms.repository.LegajoRepository;
import com.censoms.repository.UsuarioRepository;
import com.censoms.security.SecurityUser;
import com.censoms.service.UdoScopeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UdoScopeServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private LegajoRepository legajoRepository;

    @InjectMocks
    private UdoScopeService udoScopeService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void restringePersonaALaUdoAsignada() {
        UdoPresupuestaria udoAsignada = udo(10L);
        UdoPresupuestaria otraUdo = udo(20L);
        Legajo legajoAsignado = legajo(udoAsignada);
        Legajo legajoDeOtraUdo = legajo(otraUdo);
        autenticar(usuario(udoAsignada, false));
        when(legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(1L))
                .thenReturn(Optional.of(legajoAsignado));
        when(legajoRepository.findFirstByPersona_IdPersonaOrderByIdLegajoDesc(2L))
                .thenReturn(Optional.of(legajoDeOtraUdo));

        assertTrue(udoScopeService.canAccessPerson(1L));
        assertFalse(udoScopeService.canAccessPerson(2L));
    }

    @Test
    void sinUdoNoPermiteConsultarPersonasYTodasLasUdosNoRestringe() {
        autenticar(usuario(null, false));
        assertFalse(udoScopeService.canAccessPerson(1L));

        autenticar(usuario(null, true));
        assertTrue(udoScopeService.canAccessPerson(1L));
    }

    private void autenticar(Usuario usuario) {
        SecurityUser principal = new SecurityUser(usuario);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        List.of(new SimpleGrantedAuthority("PERSONAS_READ"))));
    }

    private Usuario usuario(UdoPresupuestaria udo, boolean todasUdos) {
        Usuario usuario = new Usuario();
        usuario.setUdo(udo);
        usuario.setTodasUdos(todasUdos);
        return usuario;
    }

    private UdoPresupuestaria udo(Long id) {
        UdoPresupuestaria udo = mock(UdoPresupuestaria.class);
        when(udo.getIdUdo()).thenReturn(id);
        return udo;
    }

    private Legajo legajo(UdoPresupuestaria udo) {
        Legajo legajo = mock(Legajo.class);
        when(legajo.getUdo()).thenReturn(udo);
        return legajo;
    }
}
