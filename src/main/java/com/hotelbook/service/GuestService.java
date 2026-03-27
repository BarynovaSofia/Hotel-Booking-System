package com.hotelbook.service;

import com.hotelbook.entity.Guest;
import com.hotelbook.repository.GuestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// GuestService - сервис для обработки бизнес-логики гостей
@Service
public class GuestService {
    private GuestRepository guestRepository;

    /**
     * Constructor Injection - способ внедрения зависимостей
     * @param guestRepository - репозиторий для работы с гостями
     */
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
     * @return Guest - найденный гость
     * @throws RuntimeException если гость не найден
     */
    public Guest getGuestById(int id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Guest not found with id: " + id));
    }

    /**
     * Получить гостя по email
     * @param email - email гостя для поиска
     * @return Guest - найденный гость
     * @throws RuntimeException если гость не найден
     */
    public Guest getGuestByEmail(String email) {
        return guestRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("Guest not found with email: " + email));

    }

    /**
     * Создать нового гостя (зарегистрировать в системе)
     * 1. Проверяем не существует ли уже гость с таким email
     * 2. Если существует - выбрасываем ошибку
     * 3. Если нет - сохраняем гостя в БД
     * 4. Возвращаем сохранённого гостя (с ID)
     *
     * @param guest - объект гостя для сохранения
     * @return Guest - сохранённый гость (с ID)
     * @throws RuntimeException если email уже зарегистрирован
     */
    public Guest createGuest(Guest guest) {
        if (guestRepository.existsByEmailIgnoreCase(guest.getEmail())) {
            throw new RuntimeException("Guest with email " + guest.getEmail() + " already exists");
        }
        return guestRepository.save(guest);
    }

    /**
     * Обновить информацию гостя
     * @param guest - гость с обновлёнными данными
     * @return Guest - обновленный гость
     */
    public Guest updateGuest(Guest guest) {
        return guestRepository.save(guest);
    }

    /**
     * Удалить гостя по ID
     * @param id - ID гостя для удаления
     */
    public void deleteGuest(int id) {
        guestRepository.deleteById(id);
    }
}
