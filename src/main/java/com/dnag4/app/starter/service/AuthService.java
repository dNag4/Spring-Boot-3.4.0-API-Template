package com.dnag4.app.starter.service;

import com.dnag4.app.starter.payload.request.LoginRequest;
import com.dnag4.app.starter.payload.response.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {
    ApiResponse Login(String agent, HttpServletRequest srequest, LoginRequest request);

}
