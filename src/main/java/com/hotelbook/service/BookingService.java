package com.hotelbook.service;

import com.hotelbook.entity.Booking;
import com.hotelbook.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// BookingService - сервис для обработки бизнес-логики бронирований
@Service
public class BookingService {
    private BookingRepository bookingRepository;

    /**
     * Constructor Injection - способ внедрения зависимостей
     * @param bookingRepository - репозиторий для работы с бронированиями
     */
    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    /**
     * Получить все бронирования из БД
     * @return List<Booking> - список всех бронирований
     */
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    /**
     * Получить бронирование по ID
     * @param id - ID бронирования для поиска
     * @return Booking - найденное бронирование
     * @throws RuntimeException если бронирование не найдено
     */
    public Booking getBookingById(int id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
    }

    /**
     * Получить все бронирования с определённым статусом
     * @param status - статус для поиска (PENDING, CONFIRMED, CANCELLED)
     * @return List<Booking> - список бронирований с этим статусом
     */
    public List<Booking> getBookingsByStatus(String status) {
        return bookingRepository.findByStatus(status);
    }

    /**
     * Создать новое бронирование
     * @param booking - объект бронирования для сохранения
     * @return Booking - сохранённое бронирование (с ID)
     */
    public Booking createBooking(Booking booking) {
        if (booking.getCheckInDate().isAfter(booking.getCheckOutDate())) {
            throw new RuntimeException("Check-in date must be before check-out date");
        }
        return bookingRepository.save(booking);
    }

    /**
     * Обновить бронирование
     * @param booking - бронирование с обновлёнными данными
     * @return Booking - обновленное бронирование
     */
    public Booking updateBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    /**
     * Подтвердить бронирование (изменить статус на CONFIRMED)
     * @param id - ID бронирования для подтверждения
     * @return Booking - обновленное бронирование
     */
    public Booking confirmBooking(int id) {
        Booking booking = getBookingById(id);
        booking.setStatus("CONFIRMED");
        return bookingRepository.save(booking);
    }

    /**
     * Отменить бронирование
     * @param id - ID бронирования для отмены
     * @return Booking - обновленное бронирование
     */
    public Booking cancelBooking(int id) {
        Booking booking = getBookingById(id);
        booking.setStatus("CANCELLED");
        return bookingRepository.save(booking);
    }

    /**
     * Удалить бронирование по ID
     * @param id - ID бронирования для удаления
     */
    public void deleteBooking(int id) {
        bookingRepository.deleteById(id);
    }
}
