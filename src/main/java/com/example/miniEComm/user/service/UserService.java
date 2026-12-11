
package com.example.miniEComm.user.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.miniEComm.user.dto.ChangePasswordRequestDTO;
import com.example.miniEComm.user.dto.UpdateUserRequestDTO;
import com.example.miniEComm.user.entity.User;
import com.example.miniEComm.user.enums.Roles;
import com.example.miniEComm.user.exception.InvalidCredentialsException;
import com.example.miniEComm.user.exception.InvalidCurrentPasswordException;
import com.example.miniEComm.user.exception.UserAlreadyExistsException;
import com.example.miniEComm.user.exception.UserNotFoundException;
import com.example.miniEComm.user.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // USER REGISTRATION
    public User registerUser(User user) {

        String email = user.getEmail();
        String password = user.getPassword();

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(
                "Email already registered"
            );
        }

        user.setPassword(passwordEncoder.encode(password));

        return userRepository.save(user);
    }

    // ID-BASED SEARCH
    public User getUserById(UUID id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                    "User not found with ID: " + id
                ));
    }

    // PROFILE UPDATE
    public User updateUser(UUID id, UpdateUserRequestDTO request) {

        User user = getUserById(id);

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhoneNumber(request.getPhoneNumber());

        return userRepository.save(user);
    }

    // DELETE PROFILE
    public void deleteUser(UUID id) {

        User user = getUserById(id);

        userRepository.delete(user);
    }

    // AUTHENTICATE USER
    public User authenticate(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException(
                    "Invalid email or password"
                ));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException(
                "Invalid email or password"
            );
        }

        return user;
    }

    // PASSWORD CHANGE
    public void changePassword(
            UUID id,
            ChangePasswordRequestDTO request) {

        User user = getUserById(id);

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new InvalidCurrentPasswordException(
                "Current password is incorrect"
            );
        }

        user.setPassword(
            passwordEncoder.encode(request.getNewPassword())
        );

        userRepository.save(user);
    }

    // PROMOTE USER TO ADMIN
    public User makeAdmin(UUID id) {

        User user = getUserById(id);

        user.setRole(Roles.ADMIN);

        return userRepository.save(user);
    }

    // GET ALL USERS (PAGINATED)
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }
}
