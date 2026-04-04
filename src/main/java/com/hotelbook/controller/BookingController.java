package com.hotelbook.controller;


import com.hotelbook.entity.Booking;
import com.hotelbook.entity.Guest;
import com.hotelbook.entity.Room;
import com.hotelbook.service.BookingService;
import com.hotelbook.service.GuestService;
import com.hotelbook.service.RoomService;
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
    private GuestService guestService;
    private RoomService roomService;
    private BookingService bookingService;

    public BookingController(BookingService bookingService, GuestService guestService, RoomService roomService) {
        this.bookingService = bookingService;
        this.guestService = guestService;
        this.roomService = roomService;
    }

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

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
     * @param guestId - ID гостя
     * @param roomId - ID номера
     * @param booking - данные бронирования (даты и цена)
     * @return Booking - сохранённое бронирование с ID
     */
    @PostMapping
    public Booking createBooking(
            @RequestParam int guestId,
            @RequestParam int roomId,
            @RequestBody Booking booking) {

        Guest guest = guestService.getGuestById(guestId);
        Room room = roomService.getRoomById(roomId);

        booking.setGuest(guest);
        booking.setRoom(room);

        // Сохраняем бронирование с реальными объектами
        return bookingService.createBooking(booking);
    }

    @PutMapping("/{id}")
    public Booking updateBooking(@PathVariable int id, @RequestBody Booking booking) {
        booking.setId(id);
        return bookingService.updateBooking(booking);
    }

    @PutMapping("/{id}/confirm")
    public Booking confirmBooking(@PathVariable int id) {
        return bookingService.confirmBooking(id);
    }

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
