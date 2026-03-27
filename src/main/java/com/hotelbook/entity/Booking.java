package com.hotelbook.entity;

import jakarta.persistence.*;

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
    private LocalDate checkInDate;

    //Дата выезда
    @Column(nullable = false)
    private LocalDate checkOutDate;

    /**
     * Общая цена бронирования
     * Рассчитывается как: (цена номера) * (количество ночей)
     * @Column(nullable = false) - поле ОБЯЗАТЕЛЬНОЕ
     */
    @Column(nullable = false)
    private double totalPrice;

    /**
     * Статус бронирования
     * Возможные значения: "PENDING", "CONFIRMED", "CANCELLED"
     * - PENDING (в ожидании) - только что создано, ждёт подтверждения
     * - CONFIRMED (подтверждено) - администратор одобрил
     * - CANCELLED (отменено) - гость отменил или администратор отменил
     * @Column(nullable = false) - поле ОБЯЗАТЕЛЬНОЕ
     */
    @Column(nullable = false)
    private String status;

    /**
     * Дата и время создания бронирования
     * Устанавливается автоматически при создании
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

        //----- КОНСТРУКТОРЫ -----

    //Конструктор без параметров
    public Booking() {
        this.status = "PENDING"; // По умолчанию статус PENDING
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Конструктор с параметрами для создания нового бронирования
     *
     * @param checkInDate - дата заезда
     * @param checkOutDate - дата выезда
     * @param totalPrice - общая цена
     */
    public Booking(LocalDate checkInDate, LocalDate checkOutDate, double totalPrice) {
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalPrice = totalPrice;
        this.status = "PENDING"; // Новое бронирование - статус PENDING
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

    /**
     * Вычислить количество ночей бронирования
     * @return количество ночей между заездом и выездом
     */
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
                ", createdAt=" + createdAt +
                '}';
    }
}
