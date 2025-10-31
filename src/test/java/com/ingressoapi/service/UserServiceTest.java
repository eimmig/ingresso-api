package com.ingressoapi.service;

import com.ingressoapi.exception.BusinessException;
import com.ingressoapi.exception.ResourceNotFoundException;
import com.ingressoapi.model.User;
import com.ingressoapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@email.com");
        testUser.setPassword("password123");
        testUser.setRole(User.UserRole.CUSTOMER);
    }

    @Test
    void shouldCreateUserSuccessfully() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User createdUser = userService.createUser(testUser);

        assertNotNull(createdUser);
        assertEquals(testUser.getEmail(), createdUser.getEmail());
        verify(userRepository, times(1)).existsByEmail(testUser.getEmail());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void shouldThrowExceptionWhenEmailExists() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> userService.createUser(testUser)
        );

        assertTrue(exception.getMessage().contains("Email already registered"));
        verify(userRepository, times(1)).existsByEmail(testUser.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldGetUserByIdSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        User foundUser = userService.getUserById(1L);

        assertNotNull(foundUser);
        assertEquals(testUser.getId(), foundUser.getId());
        assertEquals(testUser.getEmail(), foundUser.getEmail());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(999L));
        verify(userRepository, times(1)).findById(999L);
    }

    @Test
    void shouldGetUserByEmailSuccessfully() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        User foundUser = userService.getUserByEmail("test@email.com");

        assertNotNull(foundUser);
        assertEquals(testUser.getEmail(), foundUser.getEmail());
        verify(userRepository, times(1)).findByEmail("test@email.com");
    }

    @Test
    void shouldGetAllUsersSuccessfully() {
        User user2 = new User();
        user2.setId(2L);
        user2.setEmail("user2@email.com");
        
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, user2));

        List<User> users = userService.getAllUsers();

        assertNotNull(users);
        assertEquals(2, users.size());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void shouldLoginSuccessfully() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        User loggedUser = userService.login("test@email.com", "password123");

        assertNotNull(loggedUser);
        assertEquals(testUser.getEmail(), loggedUser.getEmail());
        verify(userRepository, times(1)).findByEmail("test@email.com");
    }

    @Test
    void shouldThrowExceptionWithWrongPassword() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> userService.login("test@email.com", "wrongpassword")
        );

        assertTrue(exception.getMessage().contains("Invalid credentials"));
    }

    @Test
    void shouldDeleteUserSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        doNothing().when(userRepository).delete(any(User.class));

        userService.deleteUser(1L);

        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).delete(testUser);
    }
}
