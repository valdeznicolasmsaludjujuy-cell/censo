package com.censoms;

import com.censoms.domain.Rol;
import com.censoms.domain.UdoPresupuestaria;
import com.censoms.domain.Usuario;
import com.censoms.dto.UsuarioRequest;
import com.censoms.dto.UsuarioResponse;
import com.censoms.repository.RolRepository;
import com.censoms.repository.UdoPresupuestariaRepository;
import com.censoms.repository.UsuarioRepository;
import com.censoms.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private UdoPresupuestariaRepository udoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void permiteAsignarUdoAUnaCuentaAdminSinQuitarleAccesoGlobal() {
        Usuario usuario = new Usuario();
        usuario.setUsername("admin.secundario");
        usuario.setApellidoNombre("Administrador");

        Rol rolAdmin = new Rol("ADMIN", "Administrador", null);
        UdoPresupuestaria udo = mock(UdoPresupuestaria.class);
        when(udo.getIdUdo()).thenReturn(12L);
        when(udo.getDescripcion()).thenReturn("UDO de prueba");
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(usuario));
        when(rolRepository.findByCodigo("ADMIN")).thenReturn(Optional.of(rolAdmin));
        when(udoRepository.findById(12L)).thenReturn(Optional.of(udo));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        UsuarioRequest request = new UsuarioRequest();
        request.setUsername("admin.secundario");
        request.setApellidoNombre("Administrador");
        request.setEnabled(true);
        request.setMustChangePassword(false);
        request.setIdUdo(12L);
        request.setRoles(Set.of("ADMIN"));

        UsuarioResponse response = usuarioService.actualizar(5L, request);

        assertSame(udo, usuario.getUdo());
        assertTrue(usuario.isTodasUdos());
        assertEquals(12L, response.getIdUdo());
        assertEquals("UDO de prueba", response.getUdoDescripcion());
        assertTrue(response.isTodasUdos());
    }
}
