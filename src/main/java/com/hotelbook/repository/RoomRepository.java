package com.hotelbook.repository;

import com.hotelbook.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * RoomRepository - интерфейс для работы с таблицей rooms в БД
 * JpaRepository предоставляет готовые методы:
 * - findAll() - получить все номера
 * - findById(int id) - получить номер по ID
 * - save(Room room) - сохранить номер в БД
 * - delete(Room room) - удалить номер
 * - deleteById(int id) - удалить номер по ID
 */

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {
}
