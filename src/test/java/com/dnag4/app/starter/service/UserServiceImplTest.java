package com.dnag4.app.starter.service;

import com.dnag4.app.starter.model.Role;
import com.dnag4.app.starter.model.User;
import com.dnag4.app.starter.payload.request.UserRequest;
import com.dnag4.app.starter.payload.response.ApiResponse;
import com.dnag4.app.starter.repository.UserRepository;
import com.dnag4.app.starter.service.implement.UserServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl Unit Tests")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User mockUser;
    private UserRequest userRequest;

    @BeforeEach
    void setUp() {
        Role role = new Role();
        role.setId(1);
        role.setCode("ADMIN");
        role.setName("Administrator");

        mockUser = new User();
        mockUser.setId(1);
        mockUser.setUsername("admin");
        mockUser.setPassword("$2a$10$hashedpassword");
        mockUser.setName("Admin");
        mockUser.setStatus(true);
        mockUser.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        mockUser.setRoles(Set.of(role));

        userRequest = new UserRequest();
        userRequest.setUsername("newuser");
        userRequest.setPassword("password123");
        userRequest.setName("New User");
        userRequest.setStatus(true);
    }

    // =======================================================================
    // findByUsername
    // =======================================================================

    @Nested
    @DisplayName("findByUsername")
    class FindByUsername {

        @Test
        @DisplayName("Returns 200 with user data when username exists")
        void findByUsername_found_returns200() {
            when(userRepository.findByUsername("admin")).thenReturn(Optional.of(mockUser));

            ApiResponse response = userService.findByUsername("admin");

            assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
            assertThat(response.getSuccess()).isTrue();
            assertThat(response.getMessage()).isEqualTo("User retrieved successfully");
            assertThat(response.getData()).isEqualTo(mockUser);
        }

        @Test
        @DisplayName("Returns 404 when username does not exist")
        void findByUsername_notFound_returns404() {
            when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

            ApiResponse response = userService.findByUsername("ghost");

            assertThat(response.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
            assertThat(response.getSuccess()).isFalse();
            assertThat(response.getMessage()).contains("ghost");
            assertThat(response.getData()).isNull();
        }

        @Test
        @DisplayName("Returns 500 when repository throws an exception")
        void findByUsername_repositoryThrows_returns500() {
            when(userRepository.findByUsername(anyString()))
                    .thenThrow(new RuntimeException("DB connection lost"));

            ApiResponse response = userService.findByUsername("admin");

            assertThat(response.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
            assertThat(response.getSuccess()).isFalse();
            assertThat(response.getMessage()).contains("DB connection lost");
        }
    }

    // =======================================================================
    // findAll
    // =======================================================================

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Test
        @DisplayName("Returns 200 with list of users when users exist")
        void findAll_usersExist_returns200() {
            when(userRepository.findAll()).thenReturn(List.of(mockUser));

            ApiResponse response = userService.findAll();

            assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
            assertThat(response.getSuccess()).isTrue();
            assertThat(response.getMessage()).isEqualTo("Users retrieved successfully");

            @SuppressWarnings("unchecked")
            List<User> data = (List<User>) response.getData();
            assertThat(data).hasSize(1).contains(mockUser);
        }

        @Test
        @DisplayName("Returns 204 with no data when user list is empty")
        void findAll_noUsers_returns204() {
            when(userRepository.findAll()).thenReturn(Collections.emptyList());

            ApiResponse response = userService.findAll();

            assertThat(response.getStatus()).isEqualTo(HttpStatus.NO_CONTENT.value());
            assertThat(response.getSuccess()).isTrue();
            assertThat(response.getMessage()).isEqualTo("No users found");
            assertThat(response.getData()).isNull();
        }

        @Test
        @DisplayName("Returns 500 when repository throws an exception")
        void findAll_repositoryThrows_returns500() {
            when(userRepository.findAll()).thenThrow(new RuntimeException("Query failed"));

            ApiResponse response = userService.findAll();

            assertThat(response.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
            assertThat(response.getSuccess()).isFalse();
            assertThat(response.getMessage()).contains("Query failed");
        }
    }

    // =======================================================================
    // create
    // =======================================================================

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("Returns 201 with new user data when username is available")
        void create_newUser_returns201() {
            when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
            when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encoded");

            User saved = new User();
            saved.setId(10);
            saved.setUsername("newuser");
            saved.setPassword("$2a$10$encoded");
            saved.setName("New User");
            saved.setStatus(true);
            saved.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            saved.setRoles(Collections.emptySet());

            when(userRepository.save(any(User.class))).thenReturn(saved);

            ApiResponse response = userService.create(userRequest);

            assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED.value());
            assertThat(response.getSuccess()).isTrue();
            assertThat(response.getMessage()).isEqualTo("User created successfully");
            assertThat(response.getData()).isEqualTo(saved);

            verify(passwordEncoder).encode("password123");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Returns 201 with status=false when status is not provided in request")
        void create_nullStatus_defaultsFalse() {
            userRequest.setStatus(null);

            when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
            when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");

            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User u = invocation.getArgument(0);
                assertThat(u.getStatus()).isFalse();
                return u;
            });

            ApiResponse response = userService.create(userRequest);

            assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED.value());
        }

        @Test
        @DisplayName("Returns 409 when username is already taken")
        void create_duplicateUsername_returns409() {
            when(userRepository.findByUsername("newuser")).thenReturn(Optional.of(mockUser));

            ApiResponse response = userService.create(userRequest);

            assertThat(response.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
            assertThat(response.getSuccess()).isFalse();
            assertThat(response.getMessage()).contains("newuser");
            assertThat(response.getData()).isNull();

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Returns 500 when repository throws during save")
        void create_repositoryThrowsOnSave_returns500() {
            when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
            when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");
            when(userRepository.save(any(User.class))).thenThrow(new RuntimeException("Save failed"));

            ApiResponse response = userService.create(userRequest);

            assertThat(response.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
            assertThat(response.getSuccess()).isFalse();
            assertThat(response.getMessage()).contains("Save failed");
        }
    }

    // =======================================================================
    // update
    // =======================================================================

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("Returns 200 with updated user data when user exists")
        void update_userExists_returns200() {
            when(userRepository.findById(1)).thenReturn(Optional.of(mockUser));
            when(passwordEncoder.encode("newpassword")).thenReturn("$2a$10$newencoded");

            UserRequest updateRequest = new UserRequest();
            updateRequest.setName("Updated Name");
            updateRequest.setPassword("newpassword");
            updateRequest.setStatus(false);

            User updatedUser = new User();
            updatedUser.setId(1);
            updatedUser.setUsername("admin");
            updatedUser.setName("Updated Name");
            updatedUser.setStatus(false);
            updatedUser.setRoles(Collections.emptySet());

            when(userRepository.save(any(User.class))).thenReturn(updatedUser);

            ApiResponse response = userService.update(1, updateRequest);

            assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
            assertThat(response.getSuccess()).isTrue();
            assertThat(response.getMessage()).isEqualTo("User updated successfully");
            assertThat(response.getData()).isEqualTo(updatedUser);

            verify(passwordEncoder).encode("newpassword");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Does not re-encode password when password is null in request")
        void update_nullPassword_doesNotEncodePassword() {
            when(userRepository.findById(1)).thenReturn(Optional.of(mockUser));

            UserRequest updateRequest = new UserRequest();
            updateRequest.setName("Updated Name");
            updateRequest.setPassword(null);
            updateRequest.setStatus(true);

            when(userRepository.save(any(User.class))).thenReturn(mockUser);

            userService.update(1, updateRequest);

            verify(passwordEncoder, never()).encode(any());
        }

        @Test
        @DisplayName("Does not re-encode password when password is blank in request")
        void update_blankPassword_doesNotEncodePassword() {
            when(userRepository.findById(1)).thenReturn(Optional.of(mockUser));

            UserRequest updateRequest = new UserRequest();
            updateRequest.setName("Updated Name");
            updateRequest.setPassword("   ");
            updateRequest.setStatus(true);

            when(userRepository.save(any(User.class))).thenReturn(mockUser);

            userService.update(1, updateRequest);

            verify(passwordEncoder, never()).encode(any());
        }

        @Test
        @DisplayName("Returns 404 when user ID does not exist")
        void update_userNotFound_returns404() {
            when(userRepository.findById(99)).thenReturn(Optional.empty());

            ApiResponse response = userService.update(99, userRequest);

            assertThat(response.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
            assertThat(response.getSuccess()).isFalse();
            assertThat(response.getMessage()).contains("99");
            assertThat(response.getData()).isNull();

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Returns 500 when repository throws during save")
        void update_repositoryThrowsOnSave_returns500() {
            when(userRepository.findById(1)).thenReturn(Optional.of(mockUser));
            when(userRepository.save(any(User.class))).thenThrow(new RuntimeException("Update failed"));

            UserRequest updateRequest = new UserRequest();
            updateRequest.setName("Updated Name");

            ApiResponse response = userService.update(1, updateRequest);

            assertThat(response.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
            assertThat(response.getSuccess()).isFalse();
            assertThat(response.getMessage()).contains("Update failed");
        }
    }
}
