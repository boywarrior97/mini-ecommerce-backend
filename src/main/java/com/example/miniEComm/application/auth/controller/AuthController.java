package com.example.miniEComm.application.auth.controller;

import org.springframework.web.bind.annotation.*;

import com.example.miniEComm.application.auth.dto.LoginRequestDTO;
import com.example.miniEComm.application.auth.dto.LoginResponseDTO;
import com.example.miniEComm.application.auth.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponseDTO login(
            @Valid @RequestBody LoginRequestDTO request) {

        return authService.login(request);
    }
}