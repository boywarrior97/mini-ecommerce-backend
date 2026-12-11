package com.example.miniEComm.application.auth.dto;

import java.util.UUID;

public record TokenUserData(
        UUID id,
        String email,
        String role
) {}