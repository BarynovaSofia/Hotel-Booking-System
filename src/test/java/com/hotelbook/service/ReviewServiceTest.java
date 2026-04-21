package com.hotelbook.service;

import com.hotelbook.entity.Guest;
import com.hotelbook.entity.Review;
import com.hotelbook.entity.Room;
import com.hotelbook.exception.ResourceNotFoundException;
import com.hotelbook.exception.ValidationException;
import com.hotelbook.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewService reviewService;

    private Review validReview;
    private Guest testGuest;
    private Room testRoom;

    @BeforeEach
    void setUp() {
        testGuest = new Guest("Alice", "Johnson", "alice@example.com", "+1234567890");
        testGuest.setId(1);
        testRoom = new Room("101", "Double", 100.0);
        testRoom.setId(1);

        validReview = new Review(5, "Excellent room, very clean and comfortable!", testGuest, testRoom);
        validReview.setId(1);
    }

    @Test
    @DisplayName("getAllReviews: должен вернуть список всех отзывов")
    void testGetAllReviews_Success() {
        when(reviewRepository.findAll()).thenReturn(List.of(validReview));

        List<Review> result = reviewService.getAllReviews();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getRating());
        verify(reviewRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getReviewById: должен вернуть отзыв когда ID существует")
    void testGetReviewById_Success() {
        when(reviewRepository.findById(1)).thenReturn(Optional.of(validReview));

        Review result = reviewService.getReviewById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(5, result.getRating());
        verify(reviewRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("getReviewById: должен выбросить ResourceNotFoundException когда ID не существует")
    void testGetReviewById_NotFound() {
        when(reviewRepository.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.getReviewById(999)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(reviewRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("getReviewsByRating: должен вернуть отзывы с указанным рейтингом")
    void testGetReviewsByRating_Success() {
        when(reviewRepository.findByRating(5)).thenReturn(List.of(validReview));

        List<Review> result = reviewService.getReviewsByRating(5);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getRating());
        verify(reviewRepository, times(1)).findByRating(5);
    }

    @Test
    @DisplayName("getReviewsByRating: должен выбросить ValidationException если рейтинг меньше 1")
    void testGetReviewsByRating_TooLow() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> reviewService.getReviewsByRating(0)
        );

        assertTrue(exception.getMessage().contains("Rating must be between 1 and 5"));
        verify(reviewRepository, never()).findByRating(anyInt());
    }

    @Test
    @DisplayName("getReviewsByRating: должен выбросить ValidationException если рейтинг больше 5")
    void testGetReviewsByRating_TooHigh() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> reviewService.getReviewsByRating(6)
        );

        assertTrue(exception.getMessage().contains("Rating must be between 1 and 5"));
        verify(reviewRepository, never()).findByRating(anyInt());
    }

    @Test
    @DisplayName("getAverageRating: должен правильно посчитать средний рейтинг")
    void testGetAverageRating_Success() {
        Review review1 = new Review(4, "Good room, would recommend", testGuest, testRoom);
        Review review2 = new Review(5, "Excellent room, very clean!", testGuest, testRoom);
        Review review3 = new Review(3, "Average room, nothing special", testGuest, testRoom);

        when(reviewRepository.findAll()).thenReturn(List.of(review1, review2, review3));
        double average = reviewService.getAverageRating();

        assertEquals(4.0, average, 0.001);
        verify(reviewRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAverageRating: должен вернуть 0.0 если отзывов нет")
    void testGetAverageRating_NoReviews() {
        when(reviewRepository.findAll()).thenReturn(List.of());
        double average = reviewService.getAverageRating();

        assertEquals(0.0, average, 0.001);
    }

    @Test
    @DisplayName("createReview: должен создать отзыв с валидными данными")
    void testCreateReview_Success() {
        when(reviewRepository.save(any(Review.class))).thenReturn(validReview);

        Review result = reviewService.createReview(validReview);

        assertNotNull(result);
        assertEquals(5, result.getRating());
        verify(reviewRepository, times(1)).save(any(Review.class));
    }

    @Test
    @DisplayName("createReview: должен выбросить ValidationException если рейтинг невалидный")
    void testCreateReview_InvalidRating() {
        Review invalidReview = new Review();
        invalidReview.setGuest(testGuest);
        invalidReview.setRoom(testRoom);

        Review zeroRatingReview = new Review(1, "Valid comment here", testGuest, testRoom);
        Review shortCommentReview = new Review(5, "Short", testGuest, testRoom);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> reviewService.createReview(shortCommentReview)
        );

        assertTrue(exception.getMessage().contains("Comment must be at least 10 characters"));
        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    @DisplayName("deleteReview: должен удалить отзыв если он существует")
    void testDeleteReview_Success() {
        when(reviewRepository.existsById(1)).thenReturn(true);
        doNothing().when(reviewRepository).deleteById(1);

        assertDoesNotThrow(() -> reviewService.deleteReview(1));
        verify(reviewRepository, times(1)).existsById(1);
        verify(reviewRepository, times(1)).deleteById(1);
    }

    @Test
    @DisplayName("deleteReview: должен выбросить ResourceNotFoundException если отзыв не найден")
    void testDeleteReview_NotFound() {
        when(reviewRepository.existsById(999)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.deleteReview(999)
        );
        assertTrue(exception.getMessage().contains("999"));
        verify(reviewRepository, never()).deleteById(anyInt());
    }
}
