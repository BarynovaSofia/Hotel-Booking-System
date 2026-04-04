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

           //----- FOREIGN KEYS -----

    //Гость который написал отзыв
    @ManyToOne
    @JoinColumn(name = "guest_id", nullable = false)
    private Guest guest;

    //Номер/отель который оценивается в отзыве
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

           //----- КОНСТРУКТОРЫ -----

    //Конструктор без параметров для JPA/Hibernate
    public Review() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Конструктор с параметрами для создания нового отзыва
     * @param rating - оценка (1-5)
     * @param comment - текст отзыва
     * @param guest - гость который пишет отзыв
     * @param room - номер который оценивается
     */
    public Review(int rating, String comment, Guest guest, Room room) {
        this.rating = rating;
        this.comment = comment;
        this.guest = guest;
        this.room = room;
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

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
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

    public void setGuest(Guest guest) {
        this.guest = guest;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rating=" + rating +
                ", guest=" + (guest != null ? guest.getFirstName() : "null") +
                ", room=" + (room != null ? room.getRoomNumber() : "null") +
                ", createdAt=" + createdAt +
                '}';
    }
}
