package com.dnag4.app.starter.service.implement;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.dnag4.app.starter.model.User;
import com.dnag4.app.starter.payload.request.LoginRequest;
import com.dnag4.app.starter.payload.response.ApiResponse;
import com.dnag4.app.starter.repository.UserRepository;
import com.dnag4.app.starter.repository.UserRolesRepository;
import com.dnag4.app.starter.security.jwt.JwtUtils;
import com.dnag4.app.starter.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserRolesRepository userRolesRepository;

    @Autowired
    JwtUtils jwtUtils;

    @Override
    public ApiResponse Login(String agent, HttpServletRequest srequest, LoginRequest request) {
        try {
            Optional<User> userOptional = userRepository.findByUsername(request.getUsername());
            if (userOptional.isEmpty()) {
                ApiResponse response = new ApiResponse();
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setSuccess(false);
                response.setTimestamp(new Timestamp(System.currentTimeMillis()));
                response.setMessage("USER_NOT_FOUND");
                return response;
            }
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

            String userData = userDetails.getUsername();
            String jwt = jwtUtils.generateJwtToken(authentication, userData);
            HashMap<String, String> _jwt = new HashMap<String, String>();
            _jwt.put("type", "Bearer");
            _jwt.put("token", jwt);

            ApiResponse response = new ApiResponse();
            response.setStatus(HttpStatus.OK.value());
            response.setSuccess(true);
            response.setTimestamp(new Timestamp(System.currentTimeMillis()));
            response.setMessage("USER_LOGGED_IN");
            response.setData(_jwt);
            return response;

        } catch (BadCredentialsException e) {
            ApiResponse response = new ApiResponse();
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setSuccess(false);
            response.setTimestamp(new Timestamp(System.currentTimeMillis()));
            response.setMessage("WRONG_CREDENTIALS");
            return response;
        } catch (Exception e) {
            ApiResponse response = new ApiResponse();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setSuccess(false);
            response.setTimestamp(new Timestamp(System.currentTimeMillis()));
            response.setMessage("INTERNAL_SERVER_ERROR");
            return response;
        }
    }

}
