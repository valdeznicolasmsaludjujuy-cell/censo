package com.censoms.service;

import com.censoms.domain.Usuario;
import com.censoms.dto.AuthRequest;
import com.censoms.dto.AuthResponse;
import com.censoms.dto.ChangePasswordRequest;
import com.censoms.exception.ResourceNotFoundException;
import com.censoms.repository.UsuarioRepository;
import com.censoms.security.JwtService;
import com.censoms.security.SecurityUser;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService,
                       UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername().toLowerCase().trim(), request.getPassword()));
            SecurityUser user = (SecurityUser) auth.getPrincipal();
            String token = jwtService.generateAccessToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);
            return toResponse(token, refreshToken, user.getUsuario());
        } catch (Exception ex) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse me(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username.toLowerCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return toResponse(null, null, usuario);
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(String refreshToken) {
        String username;
        try {
            username = jwtService.extractUsername(refreshToken);
        } catch (Exception ex) {
            throw new BadCredentialsException("Refresh token inválido");
        }
        Usuario usuario = usuarioRepository.findByUsername(username.toLowerCase().trim())
                .orElseThrow(() -> new BadCredentialsException("Refresh token inválido"));
        SecurityUser user = new SecurityUser(usuario);
        if (!jwtService.isRefreshTokenValid(refreshToken, user)) {
            throw new BadCredentialsException("Refresh token inválido o vencido");
        }
        return toResponse(jwtService.generateAccessToken(user), jwtService.generateRefreshToken(user), usuario);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        Usuario usuario = usuarioRepository.findByUsername(username.toLowerCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        if (!passwordEncoder.matches(request.getCurrentPassword(), usuario.getPasswordHash())) {
            throw new BadCredentialsException("Contraseña actual incorrecta");
        }
        if (passwordEncoder.matches(request.getNewPassword(), usuario.getPasswordHash())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser diferente");
        }
        usuario.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        usuario.setMustChangePassword(false);
        usuarioRepository.save(usuario);
    }

    private AuthResponse toResponse(String token, String refreshToken, Usuario usuario) {
        Set<String> roles = usuario.getRoles().stream().map(r -> r.getCodigo()).collect(Collectors.toSet());
        Set<String> permisos = usuario.getRoles().stream()
                .flatMap(r -> r.getPermisos().stream())
                .map(p -> p.getCodigo())
                .collect(Collectors.toSet());
        boolean todasUdos = usuario.isTodasUdos()
                || usuario.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getCodigo()));
        return new AuthResponse(
                token,
                refreshToken,
                usuario.getUsername(),
                usuario.getApellidoNombre(),
                usuario.isMustChangePassword(),
                roles,
                permisos,
                todasUdos || usuario.getUdo() == null ? null : usuario.getUdo().getIdUdo(),
                todasUdos || usuario.getUdo() == null ? null : usuario.getUdo().getDescripcion(),
                todasUdos);
    }
}
