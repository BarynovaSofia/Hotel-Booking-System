package com.hotelbook.controller;

import com.hotelbook.entity.Review;
import com.hotelbook.service.ReviewService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//ReviewController - контроллер для обработки HTTP запросов к отзывам
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    /**
     * ReviewService - внедряется через конструктор
     * Используется для обработки бизнес-логики
     */
    private ReviewService reviewService;

    /**
     * Constructor Injection - внедрение зависимости через конструктор
     * @param reviewService - сервис для работы с отзывами
     */
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * GET /api/reviews - получить все отзывы
     * @return List<Review> - список всех отзывов в формате JSON
     */
    @GetMapping
    public List<Review> getAllReviews() {
        return reviewService.getAllReviews();
    }

    /**
     * GET /api/reviews/{id} - получить отзыв по ID
     * @return Review - отзыв в формате JSON
     */
    @GetMapping("/{id}")
    public Review getReviewById(@PathVariable int id) {
        return reviewService.getReviewById(id);
    }

    /**
     * GET /api/reviews/rating/{rating} - получить отзывы по рейтингу
     * Примеры:
     * - GET /api/reviews/rating/5 - все отличные отзывы
     * - GET /api/reviews/rating/1 - все плохие отзывы
     * @return List<Review> - список отзывов с этим рейтингом
     */
    @GetMapping("/rating/{rating}")
    public List<Review> getReviewsByRating(@PathVariable int rating) {
        return reviewService.getReviewsByRating(rating);
    }

    /**
     * GET /api/reviews/average - получить средний рейтинг
     * @return double - средний рейтинг всех отзывов
     */
    @GetMapping("/average")
    public double getAverageRating() {
        return reviewService.getAverageRating();
    }

    /**
     * POST /api/reviews - создать новый отзыв
     * @return Review - сохранённый отзыв (с ID и датой создания)
     */
    @PostMapping
    public Review createReview(@RequestBody Review review) {
        return reviewService.createReview(review);
    }

    /**
     * PUT /api/reviews/{id} - обновить отзыв
     * @return Review - обновленный отзыв
     */
    @PutMapping("/{id}")
    public Review updateReview(@PathVariable int id, @RequestBody Review review) {
        review.setId(id);
        return reviewService.updateReview(review);
    }

    //DELETE /api/reviews/{id} - удалить отзыв
    @DeleteMapping("/{id}")
    public void deleteReview(@PathVariable int id) {
        reviewService.deleteReview(id);
    }
}
