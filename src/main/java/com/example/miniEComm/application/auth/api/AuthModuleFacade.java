package com.example.miniEComm.application.auth.api;

import org.springframework.stereotype.Component;

import com.example.miniEComm.application.auth.dto.LoginRequestDTO;
import com.example.miniEComm.application.auth.dto.LoginResponseDTO;
import com.example.miniEComm.application.auth.service.AuthService;

@Component
public class AuthModuleFacade implements AuthModuleInterface {

    private final AuthService authService;

    public AuthModuleFacade(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        return authService.login(request);
    }
}