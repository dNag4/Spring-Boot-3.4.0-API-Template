package com.dnag4.app.starter.service;

import org.springframework.stereotype.Service;

import com.dnag4.app.starter.payload.request.UserRequest;
import com.dnag4.app.starter.payload.response.ApiResponse;

@Service
public interface UserService {
    ApiResponse findByUsername(String username);

    ApiResponse findAll();

    ApiResponse create(UserRequest request);

    ApiResponse update(Integer id, UserRequest request);
}
