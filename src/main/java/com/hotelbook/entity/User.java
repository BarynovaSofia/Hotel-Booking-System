package com.hotelbook.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * User - Entity класс для представления пользователя системы
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    //Email пользователя (используется как логин)
    @Column(nullable = false, unique = true)
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    private String email;

    //Пароль пользователя (зашифрованный!)
    @Column(nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Password cannot be empty")
    private String password;

    //Роль пользователя в системе
    @Column(nullable = false)
    @NotBlank(message = "Role cannot be empty")
    private String role;

    //Активен ли пользователь
    @Column(nullable = false)
    private boolean enabled;

              // ----- КОНСТРУКТОРЫ -----
    public User() {
        this.enabled = true;
    }

    /**
     * Конструктор с параметрами для создания нового пользователя
     * @param email - email пользователя
     * @param password - пароль (должен быть уже зашифрован!)
     * @param role - роль пользователя (GUEST или ADMIN)
     */
    public User(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.enabled = true;
    }

    public int getId() {
        return id;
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

    public boolean isEnabled() {
        return enabled;
    }


    public void setId(int id) {
        this.id = id;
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

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", enabled=" + enabled +
                '}';
    }
}
