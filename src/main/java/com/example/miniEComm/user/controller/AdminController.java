
package com.example.miniEComm.user.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import com.example.miniEComm.user.dto.PageResponseDTO;
import com.example.miniEComm.user.dto.UserResponseDTO;
import com.example.miniEComm.user.service.UserService;

@RestController
@RequestMapping("/admin/users")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    // GET ALL USERS - PAGINATED
    @GetMapping
    public PageResponseDTO<UserResponseDTO> getAllUsers(
            @PageableDefault(
                page = 0,
                size = 10,
                sort = "createdAt",
                direction = Sort.Direction.DESC
            ) Pageable pageable) {

        Page<UserResponseDTO> userPage = userService
                .getAllUsers(pageable)
                .map(UserResponseDTO::from);

        return new PageResponseDTO<>(
                userPage.getContent(),
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getTotalPages(),
                userPage.isLast()
        );
    }

    // PROMOTE USER TO ADMIN
    @PutMapping("/{id}/promote")
    public UserResponseDTO promoteUser(@PathVariable UUID id) {
        return UserResponseDTO.from(userService.makeAdmin(id));
    }
}
