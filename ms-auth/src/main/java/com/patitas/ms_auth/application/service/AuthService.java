package com.patitas.ms_auth.application.service;

import com.patitas.ms_auth.adapters.in.web.dto.AuthResponse;
import com.patitas.ms_auth.adapters.in.web.dto.LoginRequest;
import com.patitas.ms_auth.adapters.in.web.dto.RegisterRequest;
import com.patitas.ms_auth.adapters.out.persistence.UsuarioJpaRepository;
import com.patitas.ms_auth.domain.model.Rol;
import com.patitas.ms_auth.domain.model.Usuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.patitas.ms_auth.application.exception.InvalidCredentialsException;
import com.patitas.ms_auth.application.exception.UserAlreadyExistsException;

@Service
public class AuthService {

    private final UsuarioJpaRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioJpaRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {

        if (usuarioRepository.findByUsername(request.username()).isPresent()) {
            throw new UserAlreadyExistsException();
        }

        Rol rol;

        try {
            rol = Rol.valueOf(request.rol().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Rol inválido");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(request.username());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(rol);

        usuarioRepository.save(usuario);

        String token = jwtService.generateToken(usuario.getUsername(), usuario.getRol().name());

        return new AuthResponse(token);
    }


    public AuthResponse login(LoginRequest request) {

        Usuario usuario = usuarioRepository.findByUsername(request.username()).orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(usuario.getUsername(), usuario.getRol().name());

        return new AuthResponse(token);
    }

}
