package com.hotelbook.service;

import com.hotelbook.entity.Room;
import com.hotelbook.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {
    private RoomRepository roomRepository;

    /**
     * @param roomRepository - внедряемая зависимость
     */
    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /**
     * Получить все номера из БД
     * @return List<Room> - список всех номеров в отеле
     */
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    /**
     * Получить номер по ID
     * @param id - ID номера для поиска
     * @return Room - объект найденного номера
     * @throws RuntimeException если номер не найден
     */
    public Room getRoomById(int id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found with id: " + id));

    }

    /**
     * Создать новый номер в БД
     * @param room - объект номера для сохранения
     * @return Room - сохранённый номер (с ID)
     */
    public Room createdRoom(Room room) {
        return roomRepository.save(room);
    }

    /**
     * Обновить номер в БД
     * @param room - номер с обновлёнными данными
     * @return Room - обновленный номер
     */
    public Room updateRoom(Room room) {
        return roomRepository.save(room);
    }

    /**
     * Удалить номер по ID
     * @param id - ID номера для удаления
     */
    public void deleteRoom(int id) {
        roomRepository.deleteById(id);
    }
}
