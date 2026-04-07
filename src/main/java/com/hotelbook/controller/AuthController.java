package com.hotelbook.controller;

import com.hotelbook.entity.User;
import com.hotelbook.exception.AuthRequest;
import com.hotelbook.exception.AuthResponse;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    //Сервис для аутентификации
    private AuthService authService;

    /**
     * @param authService - сервис аутентификации
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * зарегистрировать нового пользователя
     * @param authRequest - данные для регистрации (email, password, role)
     * @throws ValidationException если email уже занят или пароль короткий
     */
    @PostMapping("/register")
    public User register(@Valid @RequestBody AuthRequest authRequest) {
        if (authRequest.getPassword().length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long");
        }
        String role = authRequest.getRole().toUpperCase();
        if (!role.equals("GUEST") && !role.equals("ADMIN")) {
            throw new ValidationException("Role must be either GUEST or ADMIN");
        }
        User registeredUser = authService.register(
                authRequest.getEmail(),
                authRequest.getPassword(),
                role
        );
        registeredUser.setPassword(null);
        return registeredUser;
    }

    /**
     * аутентифицировать пользователя и получить JWT токен
     * @param authRequest - данные для логина (email, password)
     * @throws ResourceNotFoundException если пользователь не найден
     * @throws ValidationException если пароль неправильный
     */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest authRequest) {
        String token = authService.login(authRequest.getEmail(), authRequest.getPassword());

        return new AuthResponse(
                token,
                authRequest.getEmail(),
                authRequest.getRole().toUpperCase()
        );
    }

    /**
     * получить информацию о текущем пользователе
     * @param email - email пользователя (берётся из Spring Security контекста)
     * @throws ResourceNotFoundException если пользователь не найден
     */
    @GetMapping("/me")
    public User getCurrentUser(@RequestParam String email) {
        User user = authService.getUserByEmail(email);
        user.setPassword(null);

        return user;
    }
}
