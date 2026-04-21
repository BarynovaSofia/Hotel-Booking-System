package com.hotelbook.service;

import com.hotelbook.entity.Guest;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.GuestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GuestServiceTest {

    @Mock
    private GuestRepository guestRepository;

    @InjectMocks
    private GuestService guestService;

    private Guest validGuest;

    @BeforeEach
    void setUp() {
        validGuest = new Guest("Alice", "Johnson", "alice@example.com", "+1234567890");
        validGuest.setId(1);
    }

    @Test
    @DisplayName("должен вернуть список всех гостей")
    void testGetAllGuests_Success() {
        when(guestRepository.findAll()).thenReturn(List.of(validGuest));
        List<Guest> result = guestService.getAllGuests();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(validGuest.getFirstName(), result.get(0).getFirstName());

        verify(guestRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("должен вернуть гостя когда ID существует")
    void testGetGuestById_Success() {
        when(guestRepository.findById(1)).thenReturn(Optional.of(validGuest));

        Guest result = guestService.getGuestById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("alice@example.com", result.getEmail());
        verify(guestRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("должен выбросить ResourceNotFoundException когда ID не существует")
    void testGetGuestById_NotFound() {
        when(guestRepository.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> guestService.getGuestById(999)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(guestRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("должен создать гостя с валидными данными")
    void testCreateGuest_Success() {
        when(guestRepository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(false);
        when(guestRepository.save(any(Guest.class))).thenReturn(validGuest);

        Guest result = guestService.createGuest(validGuest);

        assertNotNull(result);
        assertEquals("Alice", result.getFirstName());
        assertEquals("alice@example.com", result.getEmail());

        verify(guestRepository, times(1)).existsByEmailIgnoreCase("alice@example.com");
        verify(guestRepository, times(1)).save(any(Guest.class));
    }

    @Test
    @DisplayName(" должен выбросить ValidationException если email уже занят")
    void testCreateGuest_DuplicateEmail() {
        when(guestRepository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(true);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> guestService.createGuest(validGuest)
        );
        assertTrue(exception.getMessage().contains("alice@example.com"));
        verify(guestRepository, never()).save(any(Guest.class));
    }

    @Test
    @DisplayName("должен обновить гостя если он существует")
    void testUpdateGuest_Success() {
        when(guestRepository.existsById(1)).thenReturn(true);
        when(guestRepository.save(any(Guest.class))).thenReturn(validGuest);

        Guest result = guestService.updateGuest(validGuest);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(guestRepository, times(1)).existsById(1);
        verify(guestRepository, times(1)).save(any(Guest.class));
    }

    @Test
    @DisplayName("должен выбросить ResourceNotFoundException если гость не найден")
    void testUpdateGuest_NotFound() {
        when(guestRepository.existsById(1)).thenReturn(false);
        assertThrows(
                ResourceNotFoundException.class,
                () -> guestService.updateGuest(validGuest)
        );
        verify(guestRepository, never()).save(any(Guest.class));
    }

    @Test
    @DisplayName("должен удалить гостя если он существует")
    void testDeleteGuest_Success() {
        when(guestRepository.existsById(1)).thenReturn(true);
        doNothing().when(guestRepository).deleteById(1);

        assertDoesNotThrow(() -> guestService.deleteGuest(1));

        verify(guestRepository, times(1)).existsById(1);
        verify(guestRepository, times(1)).deleteById(1);
    }

    @Test
    @DisplayName("должен выбросить ResourceNotFoundException если гость не найден")
    void testDeleteGuest_NotFound() {
        when(guestRepository.existsById(999)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> guestService.deleteGuest(999)
        );
        assertTrue(exception.getMessage().contains("999")
        );
        assertTrue(exception.getMessage().contains("999"));
        verify(guestRepository, never()).deleteById(anyInt());
    }
}
