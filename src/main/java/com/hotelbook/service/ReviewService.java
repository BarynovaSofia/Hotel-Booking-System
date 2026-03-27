package com.hotelbook.service;

import com.hotelbook.entity.Review;
import com.hotelbook.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

//ReviewService - сервис для обработки бизнес-логики отзывов
@Service
public class ReviewService {
    private ReviewRepository reviewRepository;

    /**
     * Constructor Injection
     * @param reviewRepository - репозиторий для работы с отзывами
     */
    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    /**
     * Получить все отзывы из БД
     * @return List<Review> - список всех отзывов
     */
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    /**
     * Получить отзыв по ID
     * @param id - ID отзыва для поиска
     * @return Review - найденный отзыв
     * @throws RuntimeException если отзыв не найден
     */
    public Review getReviewById(int id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found with id: " + id));
    }

    /**
     * Получить все отзывы с определённым рейтингом
     * @param rating - рейтинг для поиска (1-5)
     * @return List<Review> - список отзывов с этим рейтингом
     */
    public List<Review> getReviewsByRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        return reviewRepository.findByRating(rating);
    }

    /**
     * Вычислить средний рейтинг всех отзывов
     * @return средний рейтинг (от 1 до 5)
     */
    public double getAverageRating() {
        List<Review> reviews = getAllReviews();
        if (reviews.isEmpty()) {
            return 0.0;
        }
        double sum = reviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        return sum / reviews.size();
    }

    /**
     * Создать новый отзыв
     * @param review - объект отзыва для сохранения
     * @return Review - сохранённый отзыв (с ID)
     * @throws IllegalArgumentException если рейтинг вне диапазона 1-5
     */
    public Review createReview(Review review) {
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        return reviewRepository.save(review);
    }

    /**
     * Обновить отзыв
     * @param review - отзыв с обновлёнными данными
     * @return Review - обновленный отзыв
     */
    public Review updateReview(Review review) {
        return reviewRepository.save(review);
    }

    /**
     * Удалить отзыв по ID
     * @param id - ID отзыва для удаления
     */
    public void deleteReview(int id) {
        reviewRepository.deleteById(id);
    }
}
