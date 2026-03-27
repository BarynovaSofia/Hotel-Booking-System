package com.hotelbook.entity;


import jakarta.persistence.*;

import java.time.LocalDateTime;

//Review - Entity класс для представления отзыва гостя об отеле/номере
@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /**
     * Рейтинг (оценка) отеля/номера
     * Значение от 1 до 5
     * @Column(nullable = false) - поле ОБЯЗАТЕЛЬНОЕ
     */
    @Column(nullable = false)
    private int rating;

    /**
     * Текст отзыва (комментарий от гостя)
     * @Column(columnDefinition = "TEXT") - большой текст (может быть длинным)
     */
    @Column(columnDefinition = "TEXT")
    private String comment;

    /**
     * Дата и время создания отзыва
     * Устанавливается автоматически при создании
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

           //----- КОНСТРУКТОРЫ -----

    //Конструктор без параметров для JPA/Hibernate
    public Review() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Конструктор с параметрами для создания нового отзыва
     * @param rating - оценка (1-5)
     * @param comment - текст отзыва
     */
    public Review(int rating, String comment) {
        this.rating = rating;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }

           //----- ГЕТТЕРЫ  -----

    public int getId() {
        return id;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

           //----- СЕТТЕРЫ -----

    public void setId(int id) {
        this.id = id;
    }

    /**
     * Установить рейтинг отзыва
     * @param rating - новый рейтинг (1-5)
     * @throws IllegalArgumentException если рейтинг вне диапазона 1-5
     */
    public void setRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.rating = rating;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rating=" + rating +
                ", createdAt=" + createdAt +
                '}';
    }
}
