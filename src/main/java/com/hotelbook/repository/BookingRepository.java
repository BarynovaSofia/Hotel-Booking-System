package com.hotelbook.repository;

//BookingRepository - интерфейс для работы с таблицей bookings в БД

import com.hotelbook.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {

    /**
     * Найти все бронирования по статусу
     * @param status - статус для поиска (PENDING, CONFIRMED, CANCELLED)
     * @return List<Booking> - список бронирований с этим статусом
     */
    List<Booking> findByStatus(String status);
}
