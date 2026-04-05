package com.hotelbook.service;

import com.hotelbook.entity.Guest;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.GuestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// GuestService - сервис для обработки бизнес-логики гостей
@Service
public class GuestService {
    private GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    // Получить всех гостей из БД
    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }

    /**
     * Получить гостя по ID
     * @param id - ID гостя для поиска
     * @throws ResourceNotFoundException если гость не найден
     */
    public Guest getGuestById(int id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest with id " + id + " not found"));
    }

    /**
     * Получить гостя по email
     * @param email - email гостя для поиска
     * @throws ResourceNotFoundException
     */
    public Guest getGuestByEmail(String email) {
        return guestRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with email: " + email + " not found"));

    }

    /**
     * Создать нового гостя (зарегистрировать в системе)
     * @param guest - объект гостя для сохранения
     * @return Guest - сохранённый гость (с ID)
     * @throws ValidationException если email уже зарегистрирован
     */
    public Guest createGuest(Guest guest) {
        if (guestRepository.existsByEmailIgnoreCase(guest.getEmail())) {
            throw new ValidationException("Guest with email " + guest.getEmail() + " already exists. Email must be unique.");
        }
        return guestRepository.save(guest);
    }

    /**
     * Обновить информацию гостя
     * @param guest - гость с обновлёнными данными (должен содержать ID)
     * @return Guest - обновленный гость
     * @throws ResourceNotFoundException если гость с таким ID не существует
     */
    public Guest updateGuest(Guest guest) {
        if (!guestRepository.existsById(guest.getId())) {
            throw new ResourceNotFoundException("" + guest.getId() + " not found. Cannot update non-existent guest.");
        }
        return guestRepository.save(guest);
    }

    /**
     * Удалить гостя по ID
     * @param id - ID гостя для удаления
     * @throws ResourceNotFoundException если гость не найден
     */
    public void deleteGuest(int id) {
        if (!guestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Guest with id " + id + " not found. Cannot delete non-existent guest.");
        }
    }
}
