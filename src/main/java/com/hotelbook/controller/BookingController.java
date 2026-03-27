package com.hotelbook.controller;


import com.hotelbook.entity.Booking;
import com.hotelbook.service.BookingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BookingController - контроллер для обработки HTTP запросов к бронированиям
 * @RequestMapping("/api/bookings") - базовый путь для всех методов
 * Примеры путей:
 * - GET /api/bookings - все бронирования
 * - GET /api/bookings/1 - бронирование с ID 1
 * - POST /api/bookings - создать бронирование
 * - PUT /api/bookings/1/confirm - подтвердить бронирование
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private BookingService bookingService;

    /**
     * Constructor Injection - внедрение зависимости через конструктор
     * @param bookingService - сервис для работы с бронированиями
     */
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * GET /api/bookings - получить все бронирования
     * @return List<Booking> - список всех бронирований в формате JSON
     */
    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    /**
     * GET /api/bookings/{id} - получить бронирование по ID
     * @return Booking - бронирование в формате JSON
     */
    @GetMapping("/{id}")
    public Booking getBookingById(@PathVariable int id) {
        return bookingService.getBookingById(id);
    }

    /**
     * GET /api/bookings/status/{status} - получить бронирования по статусу
     * Примеры:
     * - GET /api/bookings/status/PENDING - все ожидающие бронирования
     * - GET /api/bookings/status/CONFIRMED - все подтвержденные
     * - GET /api/bookings/status/CANCELLED - все отменённые
     * @return List<Booking> - список бронирований с этим статусом
     */
    @GetMapping("/status/{status}")
    public List<Booking> getBookingsByStatus(@PathVariable String status) {
        return bookingService.getBookingsByStatus(status);
    }

    /**
     * POST /api/bookings - создать новое бронирование
     * @RequestBody Booking booking - новое бронирование из JSON
     * @return Booking - сохранённое бронирование (с ID и статусом PENDING)
     */
    @PostMapping
    public Booking createBooking(@RequestBody Booking booking) {
        return bookingService.createBooking(booking);
    }

    /**
     * PUT /api/bookings/{id} - обновить бронирование
     * @PathVariable int id - ID бронирования для обновления
     * @RequestBody Booking booking - новые данные бронирования
     * @return Booking - обновленное бронирование
     */
    @PutMapping("/{id}")
    public Booking updateBooking(@PathVariable int id, @RequestBody Booking booking) {
        booking.setId(id);
        return bookingService.updateBooking(booking);
    }

    /**
     * PUT /api/bookings/{id}/confirm - подтвердить бронирование
     * Изменяет статус бронирования с PENDING на CONFIRMED
     * @return Booking - подтвержденное бронирование
     */
    @PutMapping("/{id}/confirm")
    public Booking confirmBooking(@PathVariable int id) {
        return bookingService.confirmBooking(id);
    }

    /**
     * PUT /api/bookings/{id}/cancel - отменить бронирование
     * Изменяет статус бронирования на CANCELLED
     * @return Booking - отменённое бронирование
     */
    @PutMapping("/{id}/cancel")
    public Booking cancelBooking(@PathVariable int id) {
        return bookingService.cancelBooking(id);
    }

    //DELETE /api/bookings/{id} - удалить бронирование
    @DeleteMapping("/{id}")
    public void deleteBooking(@PathVariable int id) {
        bookingService.deleteBooking(id);
    }
}
