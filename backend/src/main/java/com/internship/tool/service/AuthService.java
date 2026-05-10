package com.internship.tool.service;

import com.internship.tool.dto.*;
import com.internship.tool.entity.AppUser;
import com.internship.tool.exception.BadRequestException;
import com.internship.tool.repository.AppUserRepository;
import com.internship.tool.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AppUserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmail(request.email())) throw new BadRequestException("Email is already registered");
        AppUser user = new AppUser();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(encoder.encode(request.password()));
        user.setRole("ANALYST");
        users.save(user);
        return tokenFor(user);
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        return users.findByEmail(request.email()).map(this::tokenFor).orElseThrow();
    }

    private AuthResponse tokenFor(AppUser user) {
        var details = org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail()).password(user.getPasswordHash()).roles(user.getRole()).build();
        return new AuthResponse(jwtService.generate(details), user.getEmail(), user.getName(), user.getRole());
    }
}

