package com.dnag4.app.starter.service;

import com.dnag4.app.starter.model.User;
import com.dnag4.app.starter.payload.request.LoginRequest;
import com.dnag4.app.starter.payload.response.ApiResponse;
import com.dnag4.app.starter.repository.UserRepository;
import com.dnag4.app.starter.security.jwt.JwtUtils;
import com.dnag4.app.starter.service.implement.AuthServiceImpl;
import com.dnag4.app.starter.service.implement.UserDetailsImpl;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl Unit Tests")
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private HttpServletRequest httpServletRequest;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthServiceImpl authService;

    private User mockUser;
    private LoginRequest loginRequest;
    private UserDetailsImpl userDetails;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setId(1);
        mockUser.setUsername("superadmin");
        mockUser.setName("Super Admin");
        mockUser.setPassword("$2a$10$hashedpassword");
        mockUser.setStatus(true);
        mockUser.setRoles(Collections.emptySet());

        loginRequest = new LoginRequest();
        loginRequest.setUsername("superadmin");
        loginRequest.setPassword("password");

        userDetails = new UserDetailsImpl(1, "superadmin", "Super Admin",
                "$2a$10$hashedpassword", true, Collections.emptyList());
    }

    // -----------------------------------------------------------------------
    // Login — Success
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Login: returns 200 with JWT token when credentials are valid")
    void login_validCredentials_returns200WithToken() {
        when(userRepository.findByUsername("superadmin")).thenReturn(Optional.of(mockUser));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtils.generateJwtToken(authentication, "superadmin")).thenReturn("mock.jwt.token");

        ApiResponse response = authService.Login("TestAgent/1.0", httpServletRequest, loginRequest);

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
        assertThat(response.getSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("USER_LOGGED_IN");
        assertThat(response.getData()).isNotNull();

        @SuppressWarnings("unchecked")
        java.util.HashMap<String, String> tokenData = (java.util.HashMap<String, String>) response.getData();
        assertThat(tokenData.get("type")).isEqualTo("Bearer");
        assertThat(tokenData.get("token")).isEqualTo("mock.jwt.token");

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtils).generateJwtToken(authentication, "superadmin");
    }

    // -----------------------------------------------------------------------
    // Login — User Not Found
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Login: returns 401 with USER_NOT_FOUND when username does not exist")
    void login_userNotFound_returns401() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());
        loginRequest.setUsername("unknown");

        ApiResponse response = authService.Login("TestAgent/1.0", httpServletRequest, loginRequest);

        assertThat(response.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(response.getSuccess()).isFalse();
        assertThat(response.getMessage()).isEqualTo("USER_NOT_FOUND");
        assertThat(response.getData()).isNull();

        verify(authenticationManager, never()).authenticate(any());
    }

    // -----------------------------------------------------------------------
    // Login — Wrong Password
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Login: returns 401 with WRONG_CREDENTIALS when password is incorrect")
    void login_wrongPassword_returns401() {
        when(userRepository.findByUsername("superadmin")).thenReturn(Optional.of(mockUser));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        ApiResponse response = authService.Login("TestAgent/1.0", httpServletRequest, loginRequest);

        assertThat(response.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(response.getSuccess()).isFalse();
        assertThat(response.getMessage()).isEqualTo("WRONG_CREDENTIALS");
        assertThat(response.getData()).isNull();
    }

    // -----------------------------------------------------------------------
    // Login — Unexpected Exception
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Login: returns 500 when an unexpected exception occurs")
    void login_unexpectedException_returns500() {
        when(userRepository.findByUsername("superadmin")).thenReturn(Optional.of(mockUser));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Unexpected DB error"));

        ApiResponse response = authService.Login("TestAgent/1.0", httpServletRequest, loginRequest);

        assertThat(response.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(response.getSuccess()).isFalse();
        assertThat(response.getMessage()).isEqualTo("INTERNAL_SERVER_ERROR");
    }

    // -----------------------------------------------------------------------
    // Login — Timestamp is always set
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Login: response always contains a non-null timestamp")
    void login_responseAlwaysHasTimestamp() {
        when(userRepository.findByUsername("superadmin")).thenReturn(Optional.of(mockUser));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtils.generateJwtToken(any(), any())).thenReturn("token");

        ApiResponse response = authService.Login("agent", httpServletRequest, loginRequest);

        assertThat(response.getTimestamp()).isNotNull();
    }
}
