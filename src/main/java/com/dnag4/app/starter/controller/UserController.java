package com.dnag4.app.starter.controller;

import java.sql.Timestamp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dnag4.app.starter.payload.request.UserRequest;
import com.dnag4.app.starter.payload.response.ApiResponse;
import com.dnag4.app.starter.service.UserService;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    UserService userService;

    @GetMapping()
    public ResponseEntity<ApiResponse> getUser(@RequestParam(value = "find", required = false) String username) {
        ApiResponse response = new ApiResponse();
        try {
            if (username != null) {
                response = userService.findByUsername(username);
            } else {
                response = userService.findAll();
            }
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setSuccess(false);
            response.setTimestamp(new Timestamp(System.currentTimeMillis()));
            response.setMessage(e.getMessage());
            return ResponseEntity.status(response.getStatus()).body(response);
        }
    }

    @PostMapping()
    public ResponseEntity<ApiResponse> createUser(@RequestBody UserRequest request) {
        ApiResponse response = new ApiResponse();
        try {
            response = userService.create(request);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setSuccess(false);
            response.setTimestamp(new Timestamp(System.currentTimeMillis()));
            response.setMessage("INTERNAL_SERVER_ERROR");
            return ResponseEntity.status(response.getStatus()).body(response);
        }
    }

    @PostMapping("/{id}")
    public ResponseEntity<ApiResponse> updateUser(@PathVariable Integer id, @RequestBody UserRequest request) {
        ApiResponse response = new ApiResponse();
        try {
            response = userService.update(id, request);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setSuccess(false);
            response.setTimestamp(new Timestamp(System.currentTimeMillis()));
            response.setMessage(e.getMessage());
            return ResponseEntity.status(response.getStatus()).body(response);
        }
    }
}
