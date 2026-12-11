package com.example.miniEComm.user.api;

import java.util.UUID;

import com.example.miniEComm.user.dto.UserModuleDTO;

public interface UserModuleInterface {

    UserModuleDTO getUserById(UUID id);

    AuthenticatedUser authenticate(String email, String password);

    record AuthenticatedUser(
            UUID id,
            String email,
            String role
    ) {}
}