package kz.benomads.saparbackend.service;

import kz.benomads.saparbackend.dto.ReviewDto;
import kz.benomads.saparbackend.dto.ReviewRequest;
import kz.benomads.saparbackend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReviewService {
    List<ReviewDto> getReviewsByTripId(Long tripId);

    List<ReviewDto> getReviewsByUserId(Long userId);

    Page<ReviewDto> getReviewsByTripId(Long tripId, Pageable pageable);

    Page<ReviewDto> getReviewsByUserId(Long userId, Pageable pageable);

    ReviewDto getUserReviewForTrip(User user, Long tripId);

    ReviewDto submitReview(User user, Long tripId, ReviewRequest request);

    ReviewDto updateReview(User user, Long tripId, Long reviewId, ReviewRequest request);

    void deleteReview(Long reviewId, User user);
}