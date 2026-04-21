package com.hotelbook.service;

import com.hotelbook.entity.Room;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.RoomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {
    private static final Logger logger = LoggerFactory.getLogger(RoomService.class);

    private RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /**
     * Получить все номера из БД
     */
    public List<Room> getAllRooms() {
        logger.debug("Fetching all rooms");
        List<Room> rooms = roomRepository.findAll();
        logger.debug("Found {} rooms", rooms.size());
        return rooms;
    }

    /**
     * Получить номер по ID
     * @throws ResourceNotFoundException если номер не найден
     */
    public Room getRoomById(int id) {
        logger.debug("Fetching room by id: {}", id);
        return roomRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Room with id {} not found", id);
                    return new ResourceNotFoundException("Room with id " + id + " not found");
                });
    }

    /**
     * Создать новый номер в БД
     * @throws ValidationException если цена некорректна
     */
    public Room createdRoom(Room room) {
        logger.info("Creating room: number={}, type={}, price={}",
                room.getRoomNumber(), room.getType(),room.getPrice());

        if (room.getPrice() <= 0) {
            logger.warn("Room creation failed - invalid price: {}", room.getPrice());
            throw new ValidationException("Room price must be greater than 0. Received: " +
                    room.getPrice());
        }
        Room saved = roomRepository.save(room);
        logger.info("Room created successfully with id: {}, number: {}",
                saved.getId(), saved.getRoomNumber());

        return saved;
    }

    /**
     * Обновить номер в БД
     * @throws ResourceNotFoundException если номер не найден
     * @throws ValidationException если цена некорректна
     */
    public Room updateRoom(Room room) {
       logger.info("Updating room with id: {}", room.getId());

       if (!roomRepository.existsById(room.getId())) {
           logger.warn("Update failed - room with id {} not found", room.getId());
           throw new ResourceNotFoundException("Room with id " + room.getId() +
                   " not found. Cannot update non-existent room.");
       }
       if (room.getPrice() <= 0) {
           logger.warn("Update failed - invalid price {} for room {}",
                   room.getPrice(), room.getId());
           throw new ValidationException("Room price must be greater than 0. Received: " +
                   room.getPrice());
       }
       Room updated = roomRepository.save(room);
       logger.info("Room {} updated successfully", updated.getId());
       return updated;
    }

    /**
     * Удалить номер по ID
     * @throws ResourceNotFoundException если номер не найден
     */
    public void deleteRoom(int id) {
        logger.info("Deleting room with id: {}", id);

        if (!roomRepository.existsById(id)) {
            logger.warn("Delete failed - room with id {} not found", id);
            throw new ResourceNotFoundException("Room with id " + id +
                    " not found. Cannot delete non-existent room.");
        }
        roomRepository.deleteById(id);
        logger.info("Room {} deleted successfully", id);
    }
}
