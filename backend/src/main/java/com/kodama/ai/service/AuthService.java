package com.kodama.ai.service;

import com.kodama.ai.dto.request.LoginRequest;
import com.kodama.ai.dto.response.AuthResponse;
import com.kodama.ai.dto.response.UserProfileResponse;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.security.CustomUserDetails;
import com.kodama.ai.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final KodamaMapper mapper;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       KodamaMapper mapper) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password())
        );
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), mapper.toUserProfile(principal));
    }

    public UserProfileResponse getCurrentUser(CustomUserDetails principal) {
        return mapper.toUserProfile(principal);
    }
}
