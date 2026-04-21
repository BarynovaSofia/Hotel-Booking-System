package com.hotelbook.repository;

import com.hotelbook.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * RoomRepository - интерфейс для работы с таблицей rooms в БД
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {
}
