package com.hotelbook.exception;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthRequest {

    //Email пользователя
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    private String email;

    //Пароль пользователя
    @NotBlank(message = "Password cannot be empty")
    private String password;

    //Роль пользователя (только для регистрации)
    @NotBlank(message = "Role cannot be empty")
    private String role;


         //----- КОНСТРУКТОРЫ -----

    public AuthRequest() {}

    /**
     * Конструктор с параметрами
     * @param email - email пользователя
     * @param password - пароль
     * @param role - роль
     */
    public AuthRequest(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
