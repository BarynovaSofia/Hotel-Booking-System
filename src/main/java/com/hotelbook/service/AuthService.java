package com.hotelbook.service;

import com.hotelbook.entity.User;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.UserRepository;
import com.hotelbook.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * AuthService - сервис для аутентификации и работы с пользователями
 */
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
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
        logger.info("Attempting to register new user with email: {}", email);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            logger.warn("Registration failed - user with email {} already exists", email);
            throw new ValidationException("User with email " + email + " already exists");
        }
        String encoderPassword = passwordEncoder.encode(password);
        User user = new User(email, encoderPassword, role);
        User saveUser = userRepository.save(user);

        logger.info("User registered successfully with id: {}, email: {}, role: {}", saveUser.getId(), email, role);
        return saveUser;
    }

    /**
     * Аутентифицировать пользователя (логин)
     * @param email - email пользователя
     * @param password - пароль в открытом виде
     * @throws ResourceNotFoundException если пользователь не найден
     * @throws ValidationException если пароль неправильный
     */
    public String login(String email, String password) {
        logger.info("Login attempt for email: {}", email);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    logger.warn("Login failed - user with email {} not found", email);
                    return new ResourceNotFoundException("User with email " + email + " not found");
    });

        if (!user.isEnabled()) {
            logger.warn("Login failed - account disabled for email: {}", email);
            throw new ValidationException("User account is disabled");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            logger.warn("Login failed - invalid password for email: {}", email);
            throw new ValidationException("Invalid password");
        }

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole());
        logger.info("Login successful for email: {}, role: {}", email, user.getRole());
        return token;
    }

    /**
     * Получить пользователя по email
     * @param email - email пользователя
     * @throws ResourceNotFoundException если пользователь не найден
     */
    public User getUserByEmail(String email) {
        logger.debug("Fetching user by email: {}", email);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    logger.warn("", email);
                    return new ResourceNotFoundException("User with email " + email + " not found");
                });

        logger.debug("User found: id={}, role={}", user.getId(), user.getRole());
        return user;
    }
}
