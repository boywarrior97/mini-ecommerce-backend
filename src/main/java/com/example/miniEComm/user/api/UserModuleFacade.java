package com.example.miniEComm.user.api;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.example.miniEComm.user.dto.UserModuleDTO;
import com.example.miniEComm.user.entity.User;
import com.example.miniEComm.user.service.UserService;

@Component
public class UserModuleFacade implements UserModuleInterface {

    private final UserService userService;

    public UserModuleFacade(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserModuleDTO getUserById(UUID id) {

        User user = userService.getUserById(id);

        return new UserModuleDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getSubscriptionType(),
                user.getRole()
        );
    }

    @Override
    public AuthenticatedUser authenticate(
            String email,
            String password) {

        User user = userService.authenticate(email, password);

        return new AuthenticatedUser(
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}