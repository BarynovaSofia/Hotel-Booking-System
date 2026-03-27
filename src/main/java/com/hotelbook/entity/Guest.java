package com.hotelbook.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Guest - Entity класс для представления гостя (посетителя отеля)
 * @Table(name = "guests") - название таблицы в БД будет "guests"
 */

@Entity
@Table(name = "guest")
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Имя гостя
    @Column(nullable = false)
    private String firstName;

    // Фамилия гостя
    @Column(nullable = false)
    private String lastName;

    /**
     * Email гостя
     * @Column(nullable = false, unique = true) - поле ОБЯЗАТЕЛЬНОЕ и УНИКАЛЬНОЕ
     * unique = true - в таблице не может быть двух гостей с одинаковым email
     */
    @Column(nullable = false, unique = true)
    private String email;

    // Номер телефона гостя
    @Column(nullable = false)
    private String phoneNumber;

    /**
     * Дата и время создания профиля гостя
     * По умолчанию текущая дата и время
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // ----- КОНСТРУКТОРЫ -----

    // Конструктор без параметров (нужен для JPA/Hibernate)
    public Guest() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Конструктор с параметрами для удобного создания новых гостей
     *
     * @param firstName - имя гостя
     * @param lastName - фамилия гостя
     * @param email - email для контакта
     * @param phoneNumber - номер телефона
     */
    public Guest(String firstName, String lastName, String email, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // ----- ГЕТТЕРЫ -----

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // ----- СЕТТЕРЫ -----

    public void setId(int id) {
        this.id = id;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Guest{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
