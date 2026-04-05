package com.hotelbook.service;

import org.springframework.stereotype.Service;
import com.hotelbook.repository.ReviewRepository;
import com.hotelbook.entity.Review;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import java.util.List;

/**
 * ReviewService - сервис для обработки бизнес-логики отзывов
 */
@Service
public class ReviewService {
    private ReviewRepository reviewRepository;

    /**
     * @param reviewRepository - репозиторий для работы с отзывами
     */
    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    /**
     * Получить все отзывы из БД
     */
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    /**
     * Получить отзыв по ID
     * @param id - ID отзыва для поиска
     * @throws ResourceNotFoundException если отзыв не найден
     */
    public Review getReviewById(int id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review with id " + id + " not found"));
    }

    /**
     * Получить все отзывы с определённым рейтингом
     * @param rating - рейтинг для поиска (1-5)
     * @throws ValidationException если рейтинг вне диапазона
     */
    public List<Review> getReviewsByRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new ValidationException(
                    "Rating must be between 1 and 5. Received: " + rating
            );
        }
        return reviewRepository.findByRating(rating);
    }

    /**
     * Вычислить средний рейтинг всех отзывов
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
     * @throws ValidationException если рейтинг некорректен
     */
    public Review createReview(Review review) {
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new ValidationException(
                    "Rating must be between 1 and 5. Received: " + review.getRating()
            );
        }
        if (review.getComment() != null && review.getComment().length() < 10) {
            throw new ValidationException(
                    "Comment must be at least 10 characters long. Received: " + review.getComment().length() + " characters"
            );
        }
        return reviewRepository.save(review);
    }

    /**
     * Обновить отзыв
     * @param review - отзыв с обновлёнными данными
     * @throws ResourceNotFoundException если отзыв не найден
     * @throws ValidationException если данные некорректны
     */
    public Review updateReview(Review review) {
        if (!reviewRepository.existsById(review.getId())) {
            throw new ResourceNotFoundException(
                    "Review with id " + review.getId() + " not found. Cannot update non-existent review."
            );
        }

        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new ValidationException(
                    "Rating must be between 1 and 5. Received: " + review.getRating()
            );
        }
        return reviewRepository.save(review);
    }

    /**
     * Удалить отзыв по ID
     * @param id - ID отзыва для удаления
     * @throws ResourceNotFoundException если отзыв не найден
     */
    public void deleteReview(int id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Review with id " + id + " not found. Cannot delete non-existent review."
            );
        }

        reviewRepository.deleteById(id);
    }
}
