package com.hotelbook.controller;

import com.hotelbook.entity.Guest;
import com.hotelbook.service.GuestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * GuestController - контроллер для обработки HTTP запросов к гостям
 * @RequestMapping("/api/guests") - базовый путь для всех методов
 * Примеры путей:
 * - GET /api/guests - все гости
 * - GET /api/guests/1 - гость с ID 1
 * - POST /api/guests - создать гостя
 */

@RestController
@RequestMapping("/api/guests")
public class GuestController {

    private GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    /**
     * GET /api/guests - получить всех гостей
     * HTTP запрос: GET http://localhost:8080/api/guests
     * @return List<Guest> - список гостей в формате JSON
     */
    @GetMapping
    public List<Guest> getAllGuests() {
        return guestService.getAllGuests();
    }

    /**
     * GET /api/guests/{id} - получить гостя по ID
     * HTTP запрос: GET http://localhost:8080/api/guests/1
     * @return Guest - гость в формате JSON
     */
    @GetMapping("/{id}")
    public Guest getGuestById(@PathVariable int id) {
        return guestService.getGuestById(id);
    }

    // создать нового гостя
    @PostMapping
    public Guest createGuest(@RequestBody Guest guest) {
        return guestService.createGuest(guest);
    }

    // обновить информацию гостя
    @PutMapping("/{id}")
    public Guest updateGuest(@PathVariable int id, @RequestBody Guest guest) {
        guest.setId(id);
        return guestService.updateGuest(guest);
    }

    // удалить гостя
    @DeleteMapping("/{id}")
    public void deleteGuest(@PathVariable int id) {
        guestService.deleteGuest(id);
    }
}
