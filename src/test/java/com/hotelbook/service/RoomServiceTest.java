package com.hotelbook.service;

import com.hotelbook.entity.Room;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.RoomRepository;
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

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private RoomService roomService;

    private Room validRoom;

    @BeforeEach
    void setUp() {
        validRoom = new Room("101", "Double", 150.0);
        validRoom.setId(1);
    }

    @Test
    @DisplayName("getAllRooms: должен вернуть список всех номеров")
    void testGetAllRooms_Success() {
        when(roomRepository.findAll()).thenReturn(List.of(validRoom));
        List<Room> result = roomService.getAllRooms();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("101", result.get(0).getRoomNumber());
        assertEquals(150.0, result.get(0).getPrice(), 0.001);

        verify(roomRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getRoomById: должен вернуть номер когда ID существует")
    void testGetRoomById_Success() {
        when(roomRepository.findById(1)).thenReturn(Optional.of(validRoom));

        Room result = roomService.getRoomById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Double", result.getType());
        assertEquals(150.0, result.getPrice(), 0.001);
        verify(roomRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("getRoomById: должен выбросить ResourceNotFoundException когда ID не существует")
    void testGetRoomById_NotFound() {
        when(roomRepository.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> roomService.getRoomById(999)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(roomRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("createdRoom: должен создать номер с валидными данными")
    void testCreatedRoom_Success() {
        when(roomRepository.save(any(Room.class))).thenReturn(validRoom);

        Room result = roomService.createdRoom(validRoom);

        assertNotNull(result);
        assertEquals("101", result.getRoomNumber());
        assertEquals("Double", result.getType());
        assertEquals(150.0, result.getPrice(), 0.001);
        assertTrue(result.isAvailable());
        verify(roomRepository, times(1)).save(any(Room.class));
    }

    @Test
    @DisplayName("createdRoom: должен выбросить ValidationException если цена равна 0")
    void testCreatedRoom_ZeroPrice() {
        Room zeroPriceRoom = new Room("102", "Single", 0.0);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> roomService.createdRoom(zeroPriceRoom)
        );

        assertTrue(exception.getMessage().contains("Room price must be greater than 0"));
        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    @DisplayName("updateRoom: должен обновить номер если он существует")
    void testUpdateRoom_Success() {
        when(roomRepository.existsById(1)).thenReturn(true);
        when(roomRepository.save(any(Room.class))).thenReturn(validRoom);

        Room result = roomService.updateRoom(validRoom);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(roomRepository, times(1)).existsById(1);
        verify(roomRepository, times(1)).save(any(Room.class));
    }

    @Test
    @DisplayName("updateRoom: должен выбросить ResourceNotFoundException если номер не найден")
    void testUpdateRoom_NotFound() {
        when(roomRepository.existsById(1)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> roomService.updateRoom(validRoom)
        );
        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    @DisplayName("updateRoom: должен выбросить ValidationException если новая цена невалидна")
    void testUpdateRoom_InvalidPrice() {
        when(roomRepository.existsById(1)).thenReturn(true);

        Room invalidPriceRoom = new Room("101", "Double", 0.0);
        invalidPriceRoom.setId(1);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> roomService.updateRoom(invalidPriceRoom)
        );

        assertTrue(exception.getMessage().contains("Room price must be greater than 0"));
        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    @DisplayName("deleteRoom: должен удалить номер если он существует")
    void testDeleteRoom_Success() {
        when(roomRepository.existsById(1)).thenReturn(true);
        doNothing().when(roomRepository).deleteById(1);

        assertDoesNotThrow(() -> roomService.deleteRoom(1));
        verify(roomRepository, times(1)).existsById(1);
        verify(roomRepository, times(1)).deleteById(1);
    }

    @Test
    @DisplayName("deleteRoom: должен выбросить ResourceNotFoundException если номер не найден")
    void testDeleteRoom_NotFound() {
        when(roomRepository.existsById(999)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> roomService.deleteRoom(999)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(roomRepository, never()).deleteById(anyInt());
    }
}
