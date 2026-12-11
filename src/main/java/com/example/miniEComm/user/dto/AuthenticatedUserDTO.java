package com.example.miniEComm.user.dto;

import java.util.UUID;

public record AuthenticatedUserDTO(
        UUID id,
        String email,
        String role
) {}