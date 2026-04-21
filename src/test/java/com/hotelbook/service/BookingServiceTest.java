package com.hotelbook.service;

import com.hotelbook.entity.Booking;
import com.hotelbook.entity.Guest;
import com.hotelbook.entity.Room;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private Booking validBooking;
    private Guest testGuest;
    private Room testRoom;

    @BeforeEach
    void setUp() {
        testGuest = new Guest("Alice", "Johnson", "alice@example.com", "+1234567890");
        testGuest.setId(1);

        testRoom = new Room("101", "Double", 100.0);
        testRoom.setId(1);

        validBooking = new Booking(
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                400.0,
                testGuest,
                testRoom
        );
        validBooking.setId(1);
    }

    @Test
    @DisplayName("должен вернуть список всех бронирований")
    void testGetAllBookings_Success() {
        when(bookingRepository.findAll()).thenReturn(List.of(validBooking));
        List<Booking> result = bookingService.getAllBookings();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PENDING", result.get(0).getStatus());
        verify(bookingRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("должен вернуть бронирование когда ID существует")
    void testGetBookingById_Success() {
        when(bookingRepository.findById(1)).thenReturn(Optional.of(validBooking));
        Booking result = bookingService.getBookingById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(400.0, result.getTotalPrice());
        verify(bookingRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("должен выбросить ResourceNotFoundException когда ID не существует")
    void testGetBookingById_NotFound() {
        when(bookingRepository.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.getBookingById(999)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(bookingRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("должен создать бронирование с валидными данными")
    void testCreateBooking_Success() {
        when(bookingRepository.save(any(Booking.class))).thenReturn(validBooking);

        Booking result = bookingService.createBooking(validBooking);

        assertNotNull(result);
        assertEquals(400.0, result.getTotalPrice());
        assertEquals("PENDING", result.getStatus());

        assertEquals("alice@example.com", result.getGuest().getEmail());
        assertEquals("101", result.getRoom().getRoomNumber());
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("должен выбросить ValidationException если checkIn позже checkOut")
    void testCreateBooking_InvalidDates() {
        Booking invalidBooking = new Booking(
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(1),
                400.0,
                testGuest,
                testRoom
        );

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> bookingService.createBooking(invalidBooking)
        );
        assertTrue(exception.getMessage().contains("Check-in date must be before check-out date"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("должен выбросить ValidationException если checkIn в прошлом")
    void testCreateBooking_PastCheckInDate() {
        Booking pastBooking = new Booking(
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(3),
                300.0,
                testGuest,
                testRoom
        );

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> bookingService.createBooking(pastBooking)
        );

        assertTrue(exception.getMessage().contains("Check-in date cannot be in the past"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("должен выбросить ValidationException если цена <= 0")
    void testCreateBooking_InvalidPrice() {
        Booking zeroPriceBooking = new Booking(
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                0.0,
                testGuest,
                testRoom
        );

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> bookingService.createBooking(zeroPriceBooking)
        );

        assertTrue(exception.getMessage().contains("Total price must be greater than 0"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("должен изменить статус на CONFIRMED")
    void testConfirmBooking_Success() {
        when(bookingRepository.findById(1)).thenReturn(Optional.of(validBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(validBooking);

        Booking result = bookingService.confirmBooking(1);

        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());
        verify(bookingRepository, times(1)).findById(1);
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("должен выбросить ResourceNotFoundException если бронирование не найдено")
    void testConfirmBooking_NotFound() {
        when(bookingRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.confirmBooking(999)
        );
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("должен изменить статус на CANCELLED")
    void testCancelBooking_Success() {
        when(bookingRepository.findById(1)).thenReturn(Optional.of(validBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(validBooking);

        Booking result = bookingService.cancelBooking(1);

        assertNotNull(result);
        assertEquals("CANCELLED", result.getStatus());
        verify(bookingRepository, times(1)).findById(1);
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("должен удалить бронирование если оно существует")
    void testDeleteBooking_Success() {
        when(bookingRepository.existsById(1)).thenReturn(true);
        doNothing().when(bookingRepository).deleteById(1);

        assertDoesNotThrow(() -> bookingService.deleteBooking(1));
        verify(bookingRepository, times(1)).existsById(1);
        verify(bookingRepository, times(1)).deleteById(1);
    }

    @Test
    @DisplayName("deleteBooking: должен выбросить ResourceNotFoundException если бронирование не найдено")
    void testDeleteBooking_NotFound() {
        when(bookingRepository.existsById(999)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.deleteBooking(999)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(bookingRepository, never()).deleteById(anyInt());
    }
}
