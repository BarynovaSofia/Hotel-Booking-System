package com.hotelbook.service;

import com.hotelbook.entity.User;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.UserRepository;
import com.hotelbook.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_PASSWORD = "password123";
    private static final String TEST_ENCODED_PASSWORD = "$2a$10$encodedPasswordHash";

    private static final String TEST_ROLE = "GUEST";
    private static final String MOCK_JWT_TOKEN = "mock-jwt-token-12345";

    @BeforeEach
    void setUp() {
        testUser = new User(TEST_EMAIL, TEST_ENCODED_PASSWORD, TEST_ROLE);
        testUser.setId(1);
    }

    @Test
    @DisplayName("должен успешно зарегистрировать нового пользователя")
    void testRegister_Success() {
        when(userRepository.existsByEmailIgnoreCase(TEST_EMAIL)).thenReturn(false);
        when(passwordEncoder.encode(TEST_PASSWORD)).thenReturn(TEST_ENCODED_PASSWORD);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = authService.register(TEST_EMAIL, TEST_PASSWORD, TEST_ROLE);

        assertNotNull(result);
        assertEquals(TEST_EMAIL, result.getEmail());
        assertEquals(TEST_ROLE, result.getRole());
        assertNotEquals(TEST_PASSWORD, result.getPassword());

        verify(userRepository, times(1)).existsByEmailIgnoreCase(TEST_EMAIL);
        verify(passwordEncoder, times(1)).encode(TEST_PASSWORD);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("должен выбросить ValidationException если email уже занят")
    void testRegister_DuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase(TEST_EMAIL)).thenReturn(true);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> authService.register(TEST_EMAIL, TEST_PASSWORD, TEST_ROLE)
        );

        assertTrue(exception.getMessage().contains(TEST_EMAIL));

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("должен вернуть JWT токен при правильных данных")
    void testLogin_Success() {
        when(userRepository.findByEmailIgnoreCase(TEST_EMAIL)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD)).thenReturn(true);
        when(jwtTokenProvider.generateToken(TEST_EMAIL, TEST_ROLE)).thenReturn(MOCK_JWT_TOKEN);

        String token = authService.login(TEST_EMAIL, TEST_PASSWORD);

        assertNotNull(token);
        assertEquals(MOCK_JWT_TOKEN, token);

        verify(userRepository, times(1)).findByEmailIgnoreCase(TEST_EMAIL);
        verify(passwordEncoder, times(1)).matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD);
        verify(jwtTokenProvider, times(1)).generateToken(TEST_EMAIL, TEST_ROLE);
    }

    @Test
    @DisplayName("должен выбросить ResourceNotFoundException если пользователь не найден")
    void testLogin_UserNotFound() {
        when(userRepository.findByEmailIgnoreCase(TEST_EMAIL)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> authService.login(TEST_EMAIL, TEST_PASSWORD)
        );

        assertTrue(exception.getMessage().contains(TEST_EMAIL));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtTokenProvider, never()).generateToken(anyString(), anyString());
    }

    @Test
    @DisplayName("должен выбросить ValidationException если пароль неправильный")
    void testLogin_WrongPassword() {
        when(userRepository.findByEmailIgnoreCase(TEST_EMAIL)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD)).thenReturn(false);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> authService.login(TEST_EMAIL, TEST_PASSWORD)
        );
        assertEquals("Invalid password", exception.getMessage());
        verify(jwtTokenProvider, never()).generateToken(anyString(), anyString());
    }

    @Test
    @DisplayName("должен выбросить ValidationException если аккаунт отключён")
    void testLogin_AccountDisabled() {
        User disabledUser = new User(TEST_EMAIL, TEST_ENCODED_PASSWORD, TEST_ROLE);
        disabledUser.setEnabled(false);

        when(userRepository.findByEmailIgnoreCase(TEST_EMAIL)).thenReturn(Optional.of(disabledUser));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> authService.login(TEST_EMAIL, TEST_PASSWORD)
        );

        assertEquals("User account is disabled", exception.getMessage());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtTokenProvider, never()).generateToken(anyString(), anyString());
    }

    @Test
    @DisplayName("должен вернуть пользователя если он существует")
    void testGetUserByEmail_Success() {
        when(userRepository.findByEmailIgnoreCase(TEST_EMAIL)).thenReturn(Optional.of(testUser));

        User result = authService.getUserByEmail(TEST_EMAIL);

        assertNotNull(result);
        assertEquals(TEST_EMAIL, result.getEmail());
        assertEquals(TEST_ROLE, result.getRole());
        verify(userRepository, times(1)).findByEmailIgnoreCase(TEST_EMAIL);
    }

    @Test
    @DisplayName("должен выбросить ResourceNotFoundException если пользователь не найден")
    void testGetUserByEmail_NotFound() {
        when(userRepository.findByEmailIgnoreCase(TEST_EMAIL)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> authService.getUserByEmail(TEST_EMAIL)
        );

        assertTrue(exception.getMessage().contains(TEST_EMAIL));
        verify(userRepository, times(1)).findByEmailIgnoreCase(TEST_EMAIL);

        assertTrue(exception.getMessage().contains(TEST_EMAIL));
        verify(userRepository, times(1)).findByEmailIgnoreCase(TEST_EMAIL);
    }
}
