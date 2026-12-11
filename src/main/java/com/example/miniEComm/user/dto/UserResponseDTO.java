package com.example.miniEComm.user.dto;

import java.util.UUID;

import com.example.miniEComm.user.entity.User;
import com.example.miniEComm.user.enums.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {

    private UUID id;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private SubscriptionType subscriptionType;

    private Roles role;

    public static UserResponseDTO from(User user) {
        return new UserResponseDTO(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getPhoneNumber(),
            user.getSubscriptionType(),
            user.getRole()
        );
    }
}
