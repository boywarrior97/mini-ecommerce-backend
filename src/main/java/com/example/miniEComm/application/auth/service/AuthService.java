package com.example.miniEComm.application.auth.service;

import org.springframework.stereotype.Service;

import com.example.miniEComm.application.auth.dto.LoginRequestDTO;
import com.example.miniEComm.application.auth.dto.LoginResponseDTO;
import com.example.miniEComm.application.auth.dto.TokenUserData;
import com.example.miniEComm.user.api.UserModuleInterface;

@Service
public class AuthService {

    private final UserModuleInterface userModuleInterface;
    private final JwtService jwtService;

    public AuthService(
            UserModuleInterface userModuleInterface,
            JwtService jwtService) {
        this.userModuleInterface = userModuleInterface;
        this.jwtService = jwtService;
    }

    public LoginResponseDTO login(LoginRequestDTO request) {

        UserModuleInterface.AuthenticatedUser user =
                userModuleInterface.authenticate(
                        request.getEmail(),
                        request.getPassword()
                );

        TokenUserData tokenUser = new TokenUserData(
                user.id(),
                user.email(),
                user.role()
        );

        String token = jwtService.generateToken(tokenUser);

        return new LoginResponseDTO(
                token,
                "Bearer",
                900
        );
    }
}