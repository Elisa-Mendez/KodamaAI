package com.kodama.ai.controller;

import com.kodama.ai.dto.request.LoginRequest;
import com.kodama.ai.dto.response.AuthResponse;
import com.kodama.ai.dto.response.UserProfileResponse;
import com.kodama.ai.security.CustomUserDetails;
import com.kodama.ai.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión y sesión actual del panel administrativo")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario administrador o staff y obtener token JWT")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Consultar perfil del usuario autenticado")
    public UserProfileResponse me(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return authService.getCurrentUser(userDetails);
    }
}
