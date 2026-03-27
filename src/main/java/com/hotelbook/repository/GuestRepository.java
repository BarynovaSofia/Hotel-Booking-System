package com.hotelbook.repository;

import com.hotelbook.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * GuestRepository - интерфейс для работы с таблицей guests в БД
 * Spring Data JPA автоматически генерирует методы:
 * - findAll() - получить всех гостей
 * - findById(int id) - найти гостя по ID
 * - save(Guest guest) - сохранить гостя
 * - delete(Guest guest) - удалить гостя
 * - deleteById(int id) - удалить гостя по ID
 */
public interface GuestRepository extends JpaRepository<Guest, Integer> {

    /**
     * Найти гостя по email
     * @param email - email для поиска
     * @return Optional<Guest> - может быть гостем или пусто
     */
    Optional<Guest> findByEmailIgnoreCase(String email);

    /**
     * Проверить существует ли гость с таким email
     * @param email - email для проверки
     * @return true если существует, false если нет
     */
    boolean existsByEmailIgnoreCase(String email);
}
