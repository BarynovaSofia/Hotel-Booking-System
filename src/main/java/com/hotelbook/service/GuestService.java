package com.hotelbook.service;

import com.hotelbook.entity.Guest;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.GuestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

// GuestService - сервис для обработки бизнес-логики гостей
@Service
public class GuestService {
    private static final Logger logger = LoggerFactory.getLogger(GuestService.class);

    private GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    // Получить всех гостей из БД
    public List<Guest> getAllGuests() {
        logger.debug("Fetching all guests");
        List<Guest> guests = guestRepository.findAll();
        logger.debug("Found {} guests", guests.size());
        return guests;
    }

    /**
     * Получить гостя по ID
     * @throws ResourceNotFoundException если гость не найден
     */
    public Guest getGuestById(int id) {
        logger.debug("Fetching guest by id: {}", id);
        return guestRepository.findById(id)
                .orElseThrow(() -> {
                    return new ResourceNotFoundException("Guest with id " + id + " not found");
                });
    }

    /**
     * Получить гостя по email
     * @throws ResourceNotFoundException
     */
    public Guest getGuestByEmail(String email) {
        logger.debug("Fetching guest by email: {}", email);
        return guestRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    logger.warn("Guest with email {} not found", email);
                    return new ResourceNotFoundException("Guest not found with email: " + email);
                });

    }

    /**
     * Создать нового гостя (зарегистрировать в системе)
     * @throws ValidationException если email уже зарегистрирован
     */
    public Guest createGuest(Guest guest) {
        logger.info("Creating guest with email: {}", guest.getEmail());

        if (guestRepository.existsByEmailIgnoreCase(guest.getEmail())) {
            logger.warn("Guest creation failed - email {} already exists", guest.getEmail());

            throw new ValidationException("Guest with email " + guest.getEmail() + " already exists. Email must be unique.");
        }
        Guest saved = guestRepository.save(guest);
        logger.info("Guest created successfully with id: {}, name: {} {}",
                saved.getId(), saved.getFirstName(), saved.getLastName());
        return saved;
    }

    /**
     * Обновить информацию гостя
     * @throws ResourceNotFoundException если гость с таким ID не существует
     */
    public Guest updateGuest(Guest guest) {
        logger.info("Updating guest with id: {}", guest.getId());

        if (!guestRepository.existsById(guest.getId())) {
            logger.warn("Update failed - guest with id {} not found", guest.getId());
            throw new ResourceNotFoundException("Guest with id " + guest.getId() +
                    " not found. Cannot update non-existent guest.");
        }
        Guest update = guestRepository.save(guest);
        logger.info("Guest {} updated successfully", update.getId());
        return update;
    }

    /**
     * Удалить гостя по ID
     * @throws ResourceNotFoundException если гость не найден
     */
    public void deleteGuest(int id) {
        logger.info("Deleting guest with id: {}", id);

        if (!guestRepository.existsById(id)) {
            logger.warn("Delete failed - guest with id {} not found", id);
            throw new ResourceNotFoundException("Guest with id " + id +
                    " not found. Cannot delete non-existent guest.");
        }

        guestRepository.deleteById(id);
        logger.info("Guest {} deleted successfully", id);
    }
}
