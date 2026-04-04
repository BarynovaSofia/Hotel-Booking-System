package com.hotelbook.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Booking - Entity класс для представления бронирования номера
 * Связывает гостя, номер и период проживания
 */

@Entity
@Table(name = "bookings")
public class Booking {

    //ID бронирования - первичный ключ
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    //Дата заезда
    @Column(nullable = false)
    @NotNull(message = "Check-in date cannot be null")
    @FutureOrPresent(message = "Check-in date must be today or in the future")
    private LocalDate checkInDate;

    //Дата выезда
    @Column(nullable = false)
    @NotNull(message = "Check-out date cannot be null")
    @Future(message = "Check-out date must be in the future")
    private LocalDate checkOutDate;

    /**
     * Общая цена бронирования
     * Рассчитывается как: (цена номера) * (количество ночей)
     */
    @Column(nullable = false)
    @DecimalMin(value = "0.01", inclusive = false, message = "Total price must be greater than 0")
    private double totalPrice;

    /**
     * Статус бронирования
     * Возможные значения: "PENDING", "CONFIRMED", "CANCELLED"
     * - PENDING (в ожидании) - только что создано, ждёт подтверждения
     * - CONFIRMED (подтверждено) - администратор одобрил
     * - CANCELLED (отменено) - гость отменил или администратор отменил
     */
    @Column(nullable = false)
    private String status;

    /**
     * Дата и время создания бронирования
     * Устанавливается автоматически при создании
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

        //----- FOREIGN KEYS -----

    //Гость который делает бронирование
    @ManyToOne
    @JoinColumn(name = "guest_id", nullable = false)
    @NotNull(message = "Guest cannot be null")
    private Guest guest;

    //Номер который бронируется
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    @NotNull(message = "Room cannot be null")
    private Room room;

        //----- КОНСТРУКТОРЫ -----

    //Конструктор без параметров
    public Booking() {
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Конструктор с параметрами для создания нового бронирования
     * @param checkInDate - дата заезда
     * @param checkOutDate - дата выезда
     * @param totalPrice - общая цена
     * @param guest - гость который бронирует
     * @param room - номер который бронируется
     */
    public Booking(LocalDate checkInDate, LocalDate checkOutDate, double totalPrice, Guest guest, Room room) {
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalPrice = totalPrice;
        this.guest = guest;
        this.room = room;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

         // ----- ГЕТТЕРЫ -----


    public int getId() {
        return id;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return status;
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

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public void setStatus(String status) {
        this.status = status;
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

    //Вычислить количество ночей бронирования
    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", checkInDate=" + checkInDate +
                ", checkOutDate=" + checkOutDate +
                ", totalPrice=" + totalPrice +
                ", status='" + status + '\'' +
                ", guest=" + (guest != null ? guest.getFirstName() : "null") +
                ", room=" + (room != null ? room.getRoomNumber() : "null") +
                '}';
    }
}
