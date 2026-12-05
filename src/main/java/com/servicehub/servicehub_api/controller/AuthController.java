package com.servicehub.servicehub_api.controller;

import com.servicehub.servicehub_api.dto.AuthResponse;
import com.servicehub.servicehub_api.dto.LoginRequest;
import com.servicehub.servicehub_api.dto.RegisterRequest;
import com.servicehub.servicehub_api.dto.UserResponse;
import com.servicehub.servicehub_api.model.User;
import com.servicehub.servicehub_api.repository.UserRepository;
import com.servicehub.servicehub_api.security.JwtService;
import com.servicehub.servicehub_api.service.CustomUserDetailsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticação", description = "Cadastro, login e perfil do usuário autenticado")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager,
                          CustomUserDetailsService userDetailsService,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @Operation(summary = "Cadastrar novo cliente ou prestador")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        // RN01: E-mail único na plataforma -> 409 Conflict
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalStateException("Já existe um usuário cadastrado com este e-mail.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role().toUpperCase()); // Salva CLIENT ou PROVIDER (sem ROLE_)
        user.setIsActive(true);

        User saved = userRepository.save(user);
        URI location = URI.create("/api/v1/users/" + saved.getId());

        return ResponseEntity.created(location).body(UserResponse.from(saved));
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário e gerar token JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(normalizedEmail);
        String token = jwtService.generateToken(userDetails);

        return ResponseEntity.ok(new AuthResponse(token, "Bearer", 86400L));
    }

    @GetMapping("/me")
    @Operation(summary = "Retornar dados do usuário autenticado")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado."));
        return ResponseEntity.ok(UserResponse.from(user));
    }
}