package com.dnag4.app.starter.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dnag4.app.starter.payload.request.LoginRequest;
import com.dnag4.app.starter.payload.response.ApiResponse;
import com.dnag4.app.starter.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    AuthService authService;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestHeader(value = "User-Agent") String userAgent,
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {
        ApiResponse response = authService.Login(userAgent, request, loginRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }
}
