package com.torrevarsovia.api.service;

import com.torrevarsovia.api.domain.entity.Usuario;
import com.torrevarsovia.api.dto.AuthDTOs.LoginRequest;
import com.torrevarsovia.api.dto.AuthDTOs.LoginResponse;
import com.torrevarsovia.api.repository.UsuarioRepository;
import com.torrevarsovia.api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public LoginResponse autenticar(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());
        Usuario usuario = usuarioRepository.findByEmail(request.email()).orElseThrow();
        String token = jwtService.gerarToken(userDetails, usuario.getRole().name());

        return new LoginResponse(
                token,
                "Bearer",
                usuario.getEmail(),
                usuario.getRole().name()
        );
    }
}
