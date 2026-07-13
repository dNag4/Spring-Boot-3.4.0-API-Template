package com.dnag4.app.starter.service.implement;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dnag4.app.starter.model.User;
import com.dnag4.app.starter.payload.request.UserRequest;
import com.dnag4.app.starter.payload.response.ApiResponse;
import com.dnag4.app.starter.repository.UserRepository;
import com.dnag4.app.starter.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public ApiResponse findByUsername(String username) {
        try {
            Optional<User> userOpt = userRepository.findByUsername(username);

            if (userOpt.isEmpty()) {
                return new ApiResponse(
                        HttpStatus.NOT_FOUND.value(),
                        false,
                        new Timestamp(System.currentTimeMillis()),
                        "User not found with username: " + username,
                        null);
            }

            return new ApiResponse(
                    HttpStatus.OK.value(),
                    true,
                    new Timestamp(System.currentTimeMillis()),
                    "User retrieved successfully",
                    userOpt.get());

        } catch (Exception e) {
            return new ApiResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    false,
                    new Timestamp(System.currentTimeMillis()),
                    "An error occurred while retrieving user: " + e.getMessage(),
                    null);
        }
    }

    @Override
    public ApiResponse findAll() {
        try {
            List<User> users = userRepository.findAll();

            if (users.isEmpty()) {
                return new ApiResponse(
                        HttpStatus.NO_CONTENT.value(),
                        true,
                        new Timestamp(System.currentTimeMillis()),
                        "No users found",
                        null);
            }

            return new ApiResponse(
                    HttpStatus.OK.value(),
                    true,
                    new Timestamp(System.currentTimeMillis()),
                    "Users retrieved successfully",
                    users);

        } catch (Exception e) {
            return new ApiResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    false,
                    new Timestamp(System.currentTimeMillis()),
                    "An error occurred while retrieving users: " + e.getMessage(),
                    null);
        }
    }

    @Override
    public ApiResponse create(UserRequest request) {
        try {
            UserDetailsImpl userData = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                    .getPrincipal();
            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                return new ApiResponse(
                        HttpStatus.CONFLICT.value(),
                        false,
                        new Timestamp(System.currentTimeMillis()),
                        "Username '" + request.getUsername() + "' is already taken",
                        null);
            }

            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setName(request.getName());
            user.setStatus(request.getStatus() != null ? request.getStatus() : false);
            user.setCreatedBy(userData.getId());
            user.setCreatedAt(Timestamp.from(Instant.now()));

            User saved = userRepository.save(user);

            return new ApiResponse(
                    HttpStatus.CREATED.value(),
                    true,
                    new Timestamp(System.currentTimeMillis()),
                    "User created successfully",
                    saved);

        } catch (Exception e) {
            return new ApiResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    false,
                    new Timestamp(System.currentTimeMillis()),
                    "An error occurred while creating user: " + e.getMessage(),
                    null);
        }
    }

    @Override
    public ApiResponse update(Integer id, UserRequest request) {
        try {
            Optional<User> userOpt = userRepository.findById(id);

            if (userOpt.isEmpty()) {
                return new ApiResponse(
                        HttpStatus.NOT_FOUND.value(),
                        false,
                        new Timestamp(System.currentTimeMillis()),
                        "User not found with id: " + id,
                        null);
            }

            UserDetailsImpl userData = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                    .getPrincipal();
            User user = userOpt.get();

            user.setName(request.getName());
            if (request.getPassword() != null && !request.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(request.getPassword()));
            }
            if (request.getStatus() != null) {
                user.setStatus(request.getStatus());
            }
            user.setUpdatedBy(userData.getId());
            user.setUpdatedAt(Timestamp.from(Instant.now()));

            User updated = userRepository.save(user);

            return new ApiResponse(
                    HttpStatus.OK.value(),
                    true,
                    new Timestamp(System.currentTimeMillis()),
                    "User updated successfully",
                    updated);

        } catch (Exception e) {
            return new ApiResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    false,
                    new Timestamp(System.currentTimeMillis()),
                    "An error occurred while updating user: " + e.getMessage(),
                    null);
        }
    }
}
