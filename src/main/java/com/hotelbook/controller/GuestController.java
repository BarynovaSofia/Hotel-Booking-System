package com.hotelbook.controller;

import com.hotelbook.entity.Guest;
import com.hotelbook.service.GuestService;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

  //GuestController - контроллер для обработки HTTP запросов к гостям
@RestController
@RequestMapping("/api/guests")
public class  GuestController {

    private GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    /**
     * GET /api/guests - получить всех гостей
     * HTTP запрос: GET http://localhost:8080/api/guests
     */
    @GetMapping
    public List<Guest> getAllGuests() {
        return guestService.getAllGuests();
    }

    /**
     * GET /api/guests/{id} - получить гостя по ID
     * HTTP запрос: GET http://localhost:8080/api/guests/1
     */
    @GetMapping("/{id}")
    public Guest getGuestById(@PathVariable int id) {
        return guestService.getGuestById(id);
    }

    // создать нового гостя
    @PostMapping
    public Guest createGuest(@Valid @RequestBody Guest guest, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getAllErrors()
                    .stream()
                    .map(error -> error.getDefaultMessage())
                    .reduce("", (acc, msg) -> acc + msg + ", ");
            throw new IllegalArgumentException("Validation error: " + errorMessages);
        }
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
