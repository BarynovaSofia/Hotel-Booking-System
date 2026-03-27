package com.hotelbook.repository;

import com.hotelbook.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

//ReviewRepository - интерфейс для работы с таблицей reviews в БД
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    /**
     * Найти все отзывы с определённым рейтингом
     * @param rating - рейтинг для поиска (1-5)
     * @return List<Review> - список отзывов с этим рейтингом
     */
    List<Review> findByRating(int rating);
}
