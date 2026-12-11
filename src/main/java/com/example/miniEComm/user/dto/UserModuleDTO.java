package com.example.miniEComm.user.dto;

import java.util.UUID;

import com.example.miniEComm.user.enums.SubscriptionType;
import com.example.miniEComm.user.enums.Roles;

public record UserModuleDTO(
        UUID id,
        String firstName,
        String lastName,
        String email,
        SubscriptionType subscriptionType,
        Roles role
) {}