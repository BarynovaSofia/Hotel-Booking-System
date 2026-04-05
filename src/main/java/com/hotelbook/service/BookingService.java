package com.hotelbook.service;

import com.hotelbook.entity.Booking;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

// BookingService - сервис для обработки бизнес-логики бронирований
@Service
public class BookingService {

    private BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    /**
     * Получить все бронирования из БД
     */
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    /**
     * Получить бронирование по ID
     * @param id - ID бронирования для поиска
     * @return Booking - найденное бронирование
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    public Booking getBookingById(int id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking with id " + id + " not found"));
    }

    /**
     * Получить все бронирования с определённым статусом
     * @param status - статус для поиска (PENDING, CONFIRMED, CANCELLED)
     */
    public List<Booking> getBookingsByStatus(String status) {
        return bookingRepository.findByStatus(status);
    }

    /**
     * Создать новое бронирование
     * @param booking - объект бронирования для сохранения
     * @return Booking - сохранённое бронирование (с ID)
     * @throws ValidationException если данные бронирования некорректны
     */
    public Booking createBooking(Booking booking) {
        if (booking.getCheckInDate().isAfter(booking.getCheckOutDate())) {
            throw new ValidationException(
                    "Check-in date must be before check-out date. " +
                            "Check-in: " + booking.getCheckInDate() +
                            ", Check-out: " + booking.getCheckOutDate()
                    );
        }
        if (booking.getCheckInDate().isBefore(LocalDate.now())) {
            throw new ValidationException(
                    "Check-in date cannot be in the past. Received: " + booking.getCheckInDate()
            );
        }
        if (booking.getTotalPrice() <= 0) {
            throw new ValidationException(
                    "Total price must be greater than 0. Received: " + booking.getTotalPrice()
            );
        }
        return bookingRepository.save(booking);
    }

    /**
     * Обновить бронирование
     * @param booking - бронирование с обновлёнными данными
     * @return Booking - обновленное бронирование
     * @throws ResourceNotFoundException если бронирование не найдено
     * @throws ValidationException если данные некорректны
     */
    public Booking updateBooking(Booking booking) {
        if (!bookingRepository.existsById(booking.getId())) {
            throw new ResourceNotFoundException(
                    "Booking with id " + booking.getId() + " not found. Cannot update non-existent booking."
            );
        }
        if (booking.getCheckInDate().isAfter(booking.getCheckOutDate())) {
            throw new ValidationException(
                    "Check-in date must be before check-out date. " +
                            "Check-in: " + booking.getCheckInDate() +
                            ", Check-out: " + booking.getCheckOutDate()
            );
        }
        return bookingRepository.save(booking);
    }

    /**
     * Подтвердить бронирование (изменить статус на CONFIRMED)
     * @param id - ID бронирования для подтверждения
     * @return Booking - подтвержденное бронирование
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    public Booking confirmBooking(int id) {
        Booking booking = getBookingById(id);
        booking.setStatus("CONFIRMED");
        return bookingRepository.save(booking);
    }

    /**
     * Отменить бронирование (изменить статус на CANCELLED)
     * @param id - ID бронирования для отмены
     * @return Booking - отменённое бронирование
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    public Booking cancelBooking(int id) {
        Booking booking = getBookingById(id);
        booking.setStatus("CANCELLED");
        return bookingRepository.save(booking);
    }

    /**
     * Удалить бронирование по ID
     * @param id - ID бронирования для удаления
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    public void deleteBooking(int id) {
        if (!bookingRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Booking with id " + id + " not found. Cannot delete non-existent booking."
            );
        }
        bookingRepository.deleteById(id);
    }
}
