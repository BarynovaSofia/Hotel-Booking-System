package com.hotelbook.service;

import com.hotelbook.entity.Booking;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

// BookingService - сервис для обработки бизнес-логики бронирований
@Service
public class BookingService {
    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    /**
     * Получить все бронирования из БД
     */
    public List<Booking> getAllBookings() {
        logger.debug("Fetching all bookings");
        List<Booking> bookings = bookingRepository.findAll();
        logger.debug("Found {} bookings", bookings.size());
        return bookings;
    }

    /**
     * Получить бронирование по ID
     * @param id - ID бронирования для поиска
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    public Booking getBookingById(int id) {
        logger.debug("Fetching booking by id: {}", id);
        return bookingRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Booking with id {} not found", id);
                    return new ResourceNotFoundException("Booking with id " + id + " not found");
                });
    }

    /**
     * Получить все бронирования с определённым статусом
     * @param status - статус для поиска (PENDING, CONFIRMED, CANCELLED)
     */
    public List<Booking> getBookingsByStatus(String status) {
        logger.debug("Fetching bookings by status: {}", status);
        List<Booking> bookings = bookingRepository.findByStatus(status);
        logger.debug("Found {} bookings with status {}", bookings.size(), status);
        return bookings;
    }

    /**
     * Создать новое бронирование
     * @param booking - объект бронирования для сохранения
     * @throws ValidationException если данные бронирования некорректны
     */
    public Booking createBooking(Booking booking) {
        logger.info("Creating booking for guest: {}, room: {}, checkIn: {}, checkOut: {},",
                booking.getGuest().getEmail(),
                booking.getRoom().getRoomNumber(),
                booking.getCheckInDate(),
                booking.getCheckOutDate());

        if (booking.getCheckInDate().isAfter(booking.getCheckOutDate())) {
            logger.warn("Booking creation failed - invalid dates: checkIn={}, checkOut={}",
                    booking.getCheckInDate(), booking.getCheckOutDate());
            throw new ValidationException(
                    "Check-in date must be before check-out date. " +
                            "Check-in: " + booking.getCheckInDate() +
                            ", Check-out: " + booking.getCheckOutDate()
            );
        }
        if (booking.getCheckInDate().isBefore(LocalDate.now())) {
            logger.warn("Booking creation failed - check-in date in the past: {}", booking.getCheckInDate());

            throw new ValidationException("Check-in date cannot be in the past. Received: " + booking.getCheckInDate()
            );
        }
        if (booking.getTotalPrice() <= 0) {
            logger.warn("Booking creation failed - invalid price: {}", booking.getTotalPrice());

            throw new ValidationException("Total price must be greater than 0. Received: " + booking.getTotalPrice());
        }
        Booking saved = bookingRepository.save(booking);
        logger.info("Booking created successfully with id: {}, status: {}, totalPrice: {}",
                saved.getId(), saved.getStatus(), saved.getTotalPrice());
        return saved;
    }

    /**
     * Обновить бронирование
     * @param booking - бронирование с обновлёнными данными
     * @throws ResourceNotFoundException если бронирование не найдено
     * @throws ValidationException если данные некорректны
     */
    public Booking updateBooking(Booking booking) {
        logger.info("Updating booking with id: {}", booking.getId());

        if (!bookingRepository.existsById(booking.getId())) {
            logger.warn("Update failed - booking with id {} not found", booking.getId());
            throw new ResourceNotFoundException(
                    "Booking with id " + booking.getId() + " not found. Cannot update non-existent booking."
            );
        }
        if (booking.getCheckInDate().isAfter(booking.getCheckOutDate())) {
            logger.warn("Update failed - invalid dates for booking {}: checkIn={}, checkOut={}",
                    booking.getId(), booking.getCheckInDate(), booking.getCheckOutDate());
            throw new ValidationException(
                    "Check-in date must be before check-out date. " +
                            "Check-in: " + booking.getCheckInDate() +
                            ", Check-out: " + booking.getCheckOutDate()
            );
        }
        Booking updated = bookingRepository.save(booking);
        logger.info("Booking {} updated successfully", updated.getId());
        return updated;
    }

    /**
     * Подтвердить бронирование (изменить статус на CONFIRMED)
     * @param id - ID бронирования для подтверждения
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    public Booking confirmBooking(int id) {
        logger.info("Confirming booking with id: {}", id);
        Booking booking = getBookingById(id);
        booking.setStatus("CONFIRMED");
        Booking confirmed = bookingRepository.save(booking);
        logger.info("Booking {} confirmed successfully", id);
        return confirmed;
    }

    /**
     * Отменить бронирование (изменить статус на CANCELLED)
     * @param id - ID бронирования для отмены
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    public Booking cancelBooking(int id) {
        logger.info("Cancelling booking with id: {}", id);
        Booking booking = getBookingById(id);
        booking.setStatus("CANCELLED");
        Booking cancelled = bookingRepository.save(booking);
        logger.info("Booking {} cancelled successfully", id);
        return cancelled;
    }

    /**
     * Удалить бронирование по ID
     * @param id - ID бронирования для удаления
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    public void deleteBooking(int id) {
        logger.info("Deleting booking with id: {}", id);

        if (!bookingRepository.existsById(id)) {
            logger.warn("Delete failed - booking with id {} not found", id);
            throw new ResourceNotFoundException(
                    "Booking with id " + id + " not found. Cannot delete non-existent booking."
            );
        }
        bookingRepository.deleteById(id);
        logger.info("Booking {} deleted successfully", id);
    }
}
