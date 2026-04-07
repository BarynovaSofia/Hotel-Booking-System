package com.hotelbook.exception;

/**
 * DTO для ответа после логина/регистрации
 * Возвращаем клиенту JWT токен и информацию о пользователе
 */
public class AuthResponse {

    //JWT токен для использования в запросах
    private String token;

    //Email пользователя
    private String email;

    //Роль пользователя (GUEST, ADMIN)
    private String role;

          //----- КОНСТРУКТОРЫ -----
    public AuthResponse() {}

    /**
     * Конструктор с параметрами
     * @param token - JWT токен
     * @param email - email пользователя
     * @param role - роль пользователя
     */
    public AuthResponse(String token, String email, String role) {
        this.token = token;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
