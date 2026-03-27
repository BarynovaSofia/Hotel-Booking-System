package com.hotelbook.controller;

import com.hotelbook.entity.Room;
import com.hotelbook.service.RoomService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RoomController - контроллер для обработки HTTP запросов к номерам
 */

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    /**
     * RoomService - нужен для обработки бизнес-логики
     * Spring внедрит этот объект автоматически
     */
    private RoomService roomService;

    /**
     * Constructor Injection - внедрение зависимости через конструктор
     * @param roomService - сервис для работы с номерами
     */
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * @return List<Room> - список всех номеров в формате JSON
     */
    @GetMapping
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    /**
     * @return Room - объект номера в формате JSON
     */
    @GetMapping("/{id}")
    public Room getRoomById(@PathVariable int id) {
        return roomService.getRoomById(id);
    }

    /**
     * @return Room - сохранённый номер в формате JSON
     */
    @PostMapping
    public Room createdRoom(@RequestBody Room room) {
        return roomService.createdRoom(room);
    }

    /**
     * @return Room - обновленный номер
     */
    @PutMapping("/{id}")
    public Room updateRoom(@PathVariable int id, @RequestBody Room room) {
        room.setId(id);
        return roomService.updateRoom(room);
    }

    /**
     * DELETE /api/rooms/{id} - удалить номер
     * @PathVariable int id - ID номера для удаления
     */
    @DeleteMapping("/{id}")
    public void deleteRoom(@PathVariable int id) {
        roomService.deleteRoom(id);
    }
}
