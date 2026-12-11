
package com.example.miniEComm.user.controller;

import java.util.UUID;
import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.example.miniEComm.user.dto.ChangePasswordRequestDTO;
import com.example.miniEComm.user.dto.RegisterRequestDTO;
import com.example.miniEComm.user.dto.UpdateUserRequestDTO;
import com.example.miniEComm.user.dto.UserResponseDTO;
import com.example.miniEComm.user.entity.User;
import com.example.miniEComm.user.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserResponseDTO registerUser(
            @Valid @RequestBody RegisterRequestDTO request) {

        User user = User.create(
            request.getEmail(),
            request.getPassword(),
            request.getFirstName(),
            request.getLastName(),
            request.getPhoneNumber()
        );

        return UserResponseDTO.from(userService.registerUser(user));
    }

    @GetMapping("/me")
    public UserResponseDTO getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = getAuthenticatedUserId(jwt);
        return UserResponseDTO.from(userService.getUserById(userId));
    }

    @GetMapping("/{id}")
    public UserResponseDTO getUserById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        verifyOwnershipOrAdmin(id, jwt);

        return UserResponseDTO.from(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public UserResponseDTO updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        verifyOwner(id, jwt);

        return UserResponseDTO.from(userService.updateUser(id, request));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable UUID id,
            @Valid @RequestBody ChangePasswordRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        verifyOwner(id, jwt);

        userService.changePassword(id, request);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        verifyOwnershipOrAdmin(id, jwt);

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }

    private UUID getAuthenticatedUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private void verifyOwner(UUID requestedUserId, Jwt jwt) {
        UUID authenticatedUserId = getAuthenticatedUserId(jwt);

        if (!authenticatedUserId.equals(requestedUserId)) {
            throw new AccessDeniedException(
                "You can only modify your own account"
            );
        }
    }

    private void verifyOwnershipOrAdmin(UUID requestedUserId, Jwt jwt) {
        UUID authenticatedUserId = getAuthenticatedUserId(jwt);

        boolean isOwner = authenticatedUserId.equals(requestedUserId);
        boolean isAdmin = Objects.equals(
            jwt.getClaimAsString("role"), "ADMIN"
        );

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException(
                "You are not authorized to access this account"
            );
        }
    }
}
