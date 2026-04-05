package com.hotelbook.service;

import com.hotelbook.entity.Room;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /**
     * Получить все номера из БД
     */
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    /**
     * Получить номер по ID
     * @param id - ID номера для поиска
     * @return Room - объект найденного номера
     * @throws ResourceNotFoundException если номер не найден
     */
    public Room getRoomById(int id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room with id " + id + " not found"));

    }

    /**
     * Создать новый номер в БД
     * @param room - объект номера для сохранения
     * @return Room - сохранённый номер (с ID)
     * @throws ValidationException если цена некорректна
     */
    public Room createdRoom(Room room) {
        if (room.getPrice() <= 0) {
            throw new ValidationException("Room price must be greater than 0. Received: " + room.getPrice());
        }
        return roomRepository.save(room);
    }

    /**
     * Обновить номер в БД
     * @param room - номер с обновлёнными данными
     * @return Room - обновленный номер
     * @throws ResourceNotFoundException если номер не найден
     * @throws ValidationException если цена некорректна
     */
    public Room updateRoom(Room room) {
       if (!roomRepository.existsById(room.getId())) {
           throw new ResourceNotFoundException("Room with id " + room.getId() + " not found. Cannot update non-existent room.");
       }
       if (room.getPrice() <= 0) {
           throw new ValidationException("Room price must be greater than 0. Received: " + room.getPrice());
       }
       return roomRepository.save(room);
    }

    /**
     * Удалить номер по ID
     * @param id - ID номера для удаления
     * @throws ResourceNotFoundException если номер не найден
     */
    public void deleteRoom(int id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room with id " + id + " not found. Cannot delete non-existent room.");
        }
        roomRepository.deleteById(id);
    }
}
