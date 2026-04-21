package com.hotelbook.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger logger = LoggerFactory.getLogger(RoomService.class);

    private ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    /**
     * Получить все отзывы из БД
     */
    public List<Review> getAllReviews() {
        logger.debug("Fetching all reviews");
        List<Review> reviews = reviewRepository.findAll();
        logger.debug("Found {} reviews", reviews.size());
        return reviews;
    }

    /**
     * Получить отзыв по ID
     * @throws ResourceNotFoundException если отзыв не найден
     */
    public Review getReviewById(int id) {
        logger.debug("Fetching review by id: {}", id);
        return reviewRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Review with id {} not found", id);
                    return new ResourceNotFoundException("Review with id " + id + " not found");
                });
    }

    /**
     * Получить все отзывы с определённым рейтингом
     * @throws ValidationException если рейтинг вне диапазона
     */
    public List<Review> getReviewsByRating(int rating) {
        logger.debug("Fetching reviews by rating: {}", rating);

        if (rating < 1 || rating > 5) {
            logger.warn("Invalid rating requested: {}", rating);
            throw new ValidationException("Rating must be between 1 and 5. Received: " +
                    rating);
        }
        List<Review> reviews = reviewRepository.findByRating(rating);
        logger.debug("Found {} reviews with rating {}", reviews.size(), rating);
        return reviews;
    }

    /**
     * Вычислить средний рейтинг всех отзывов
     */
    public double getAverageRating() {
        logger.debug("Calculating average rating");
        List<Review> reviews = getAllReviews();

        if (reviews.isEmpty()) {
            logger.debug("No reviews found, returning 0.0");
            return 0.0;
        }
        double sum = reviews.stream().mapToInt(Review::getRating).sum();
        double average = sum / reviews.size();
        logger.debug("Average rating calculated: {} (from {} reviews",
                average, reviews.size());
        return average;
    }

    /**
     * Создать новый отзыв
     * @throws ValidationException если рейтинг некорректен
     */
    public Review createReview(Review review) {
        logger.info("Creating review: rating={}, guest={}, room={}",
                review.getRating(),
                review.getGuest() != null ? review.getGuest().getEmail() : "null",
                review.getRoom() != null ? review.getRoom().getRoomNumber() : "null");

        if (review.getRating() < 1 || review.getRating() > 5) {
            logger.warn("Review creation failed - invalid rating: {}", review.getRating());
            throw new ValidationException("Rating must be between 1 and 5. Received: " +
                    review.getRating());
        }
        if (review.getComment() != null && review.getComment().length() < 10) {
            logger.warn("Review creation failed - comment too short: {} characters",
                    review.getComment().length());
            throw new ValidationException("Comment must be at least 10 characters long. Received: " +
                    review.getComment().length() + " characters");
        }
        Review saved = reviewRepository.save(review);
        logger.info("Review created successfully with id: {}", saved.getId());
        return saved;
    }

    /**
     * Обновить отзыв
     * @throws ResourceNotFoundException если отзыв не найден
     * @throws ValidationException если данные некорректны
     */
    public Review updateReview(Review review) {
        logger.info("Updating review with id: {}", review.getId());

        if (!reviewRepository.existsById(review.getId())) {
            logger.warn("Update failed - review with id {} not found", review.getId());
            throw new ResourceNotFoundException("Review with id " + review.getId() + " not found. Cannot update non-existent review.");
        }
        if (review.getRating() < 1 || review.getRating() > 5) {
            logger.warn("Update failed - invalid rating {} for review {}", review.getRating(), review.getId());
            throw new ValidationException("Rating must be between 1 and 5. Received: " + review.getRating());
        }

        Review updated = reviewRepository.save(review);
        logger.info("Review {} updated successfully", updated.getId());
        return updated;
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
