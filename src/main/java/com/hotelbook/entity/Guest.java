package com.hotelbook.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
    @NotBlank(message = "First name cannot be empty")
    private String firstName;

    // Фамилия гостя
    @Column(nullable = false)
    @NotBlank(message = "Last name cannot be empty")
    private String lastName;

     //Email гостя
    @Column(nullable = false, unique = true)
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid (e.g., user@example.com)")
    private String email;

    // Номер телефона гостя
    @Column(nullable = false)
    @NotBlank(message = "Phone number cannot be empty")
    @Pattern(
            regexp = "^\\+?[0-9]{10,}$",
            message = "Phone number must contain at least 10 digits (e.g., +1234567890 or 1234567890)"
    )
    private String phoneNumber;

    /**
     * Дата и время создания профиля гостя
     * По умолчанию текущая дата и время
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // ----- ОТНОШЕНИЯ -----

    //Список всех бронирований этого гостя
    @OneToMany(mappedBy = "guest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Booking> bookings = new ArrayList<>();

    //Список всех отзывов которые написал этот гость
    @OneToMany(mappedBy = "guest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Review> reviews = new ArrayList<>();

    // ----- КОНСТРУКТОРЫ -----

    // Конструктор без параметров (нужен для JPA/Hibernate)
    public Guest() {
        this.createdAt = LocalDateTime.now();
        this.bookings = new ArrayList<>();
        this.reviews = new ArrayList<>();
    }

    /**
     * Конструктор с параметрами для удобного создания новых гостей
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
        this.createdAt = LocalDateTime.now();
        this.bookings = new ArrayList<>();
        this.reviews = new ArrayList<>();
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

    public List<Booking> getBookings() {
        return bookings;
    }

    public List<Review> getReviews() {
        return reviews;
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

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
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
                ", bookings=" + bookings.size() +
                ", reviews=" + reviews.size() +
                '}';
    }
}
