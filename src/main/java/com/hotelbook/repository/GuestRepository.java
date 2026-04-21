package com.hotelbook.repository;

import com.hotelbook.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * GuestRepository - интерфейс для работы с таблицей guests в БД
 */
public interface GuestRepository extends JpaRepository<Guest, Integer> {

    /**
     * Найти гостя по email
     * @param email - email для поиска
     */
    Optional<Guest> findByEmailIgnoreCase(String email);

    /**
     * Проверить существует ли гость с таким email
     * @param email - email для проверки
     */
    boolean existsByEmailIgnoreCase(String email);
}
