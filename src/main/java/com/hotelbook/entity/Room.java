package com.hotelbook.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Room - Entity класс для представления номера в отеле
 * @Entity - говорит Hibernate что это класс который нужно маппить на таблицу БД
 * @Table(name = "rooms") - название таблицы в БД
 */

@Entity
@Table(name = "rooms")
public class Room {

    /**
     * @Id - первичный ключ таблицы
     * @GeneratedValue - значение генерируется автоматически (как auto-increment в SQL)
     * GenerationType.IDENTITY - использует встроенный механизм БД для генерации ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /**
     * @Column - аннотация для настройки столбца
     * nullable = false - поле не может быть NULL (ОБЯЗАТЕЛЬНОЕ)
     */
    private String roomNumber;

    /**
     * Тип номера: Single, Double, Suite и т.д.
     * nullable = false - поле ОБЯЗАТЕЛЬНОЕ
     */
    @Column(nullable = false)
    private String type;

    /**
     * Цена за одну ночь (например 100.50)
     * nullable = false - поле ОБЯЗАТЕЛЬНОЕ
     */
    @Column(nullable = false)
    private double price;

    /**
     * Доступен ли номер для бронирования
     * true = свободен, false = забронирован
     * nullable = false - поле ОБЯЗАТЕЛЬНОЕ
     */
    @Column(nullable = false)
    private boolean isAvailable;

                 // ----- ОТНОШЕНИЯ -----
    //Список всех бронирований для этого номера
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Booking> bookings = new ArrayList<>();

    //Список всех отзывов для этого номера
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Review> reviews = new ArrayList<>();

                // ----- КОНСТРУКТОРЫ -----
    /**
     * Конструктор без параметров (нужен для JPA/Hibernate)
     * Hibernate использует этот конструктор когда загружает данные из БД
     */
    public Room() {}

    /**
     * Конструктор с параметрами для удобного создания новых номеров
     * @param roomNumber - номер комнаты
     * @param type - тип номера (Single, Double и т.д.)
     * @param price - цена за ночь
     */
    public Room(String roomNumber, String type, double price) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.price = price;
        this.isAvailable = true;
    }

    public int getId() {
        return id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public double getAverageRating() {
        if (reviews.isEmpty()) {
            return 0.0;
        }
        double sum = reviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        return sum / reviews.size();
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }

    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", roomNumber='" + roomNumber + '\'' +
                ", type='" + type + '\'' +
                ", price=" + price +
                ", isAvailable=" + isAvailable +
                ", bookings=" + bookings.size() +
                ", reviews=" + reviews.size() +
                ", averageRating=" + String.format("%.1f", getAverageRating()) +
                '}';
    }
}
