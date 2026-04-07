package com.hotelbook.service;

import com.hotelbook.entity.User;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.UserRepository;
import com.hotelbook.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * AuthService - сервис для аутентификации и работы с пользователями
 */
@Service
public class AuthService {
    private UserRepository userRepository;

    /**
     * Для зашифровки паролей
     */
    private PasswordEncoder passwordEncoder;

    /**
     * Для создания JWT токенов
     */
    private JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * Зарегистрировать нового пользователя
     * @param email - email нового пользователя
     * @param password - пароль в открытом виде
     * @param role - роль (GUEST или ADMIN)
     * @throws ValidationException если email уже существует
     */
    public User register(String email, String password, String role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ValidationException("User with email " + email + " already exists");
        }
        String encoderPassword = passwordEncoder.encode(password);
        User user = new User(email, encoderPassword, role);

        return userRepository.save(user);
    }

    /**
     * Аутентифицировать пользователя (логин)
     * @param email - email пользователя
     * @param password - пароль в открытом виде
     * @throws ResourceNotFoundException если пользователь не найден
     * @throws ValidationException если пароль неправильный
     */
    public String login(String email, String password) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User with email " + email + " not found"));

        if (!user.isEnabled()) {
            throw new ValidationException("User account is disabled");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ValidationException("Invalid password");
        }
        return jwtTokenProvider.generateToken(user.getEmail(), user.getRole());
    }

    /**
     * Получить пользователя по email
     * @param email - email пользователя
     * @throws ResourceNotFoundException если пользователь не найден
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User with email " + email + " not found"));
    }
}
