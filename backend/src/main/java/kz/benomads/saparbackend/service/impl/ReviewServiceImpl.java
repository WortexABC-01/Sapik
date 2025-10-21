package kz.benomads.saparbackend.service.impl;

import kz.benomads.saparbackend.dto.ReviewDto;
import kz.benomads.saparbackend.dto.ReviewRequest;
import kz.benomads.saparbackend.entity.Review;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.repository.ReviewRepository;
import kz.benomads.saparbackend.repository.TripRepository;
import kz.benomads.saparbackend.repository.UserRepository;
import kz.benomads.saparbackend.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<ReviewDto> getReviewsByTripId(Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        return reviewRepository.findByTrip(trip)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReviewDto getUserReviewForTrip(User user, Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        Optional<Review> review = reviewRepository.findByUserAndTrip(user, trip);

        return review.map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Review not found"));
    }

    @Override
    @Transactional
    public ReviewDto submitReview(User user, Long tripId, ReviewRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        // Check if user already reviewed this trip
        if (reviewRepository.existsByUserAndTrip(user, trip)) {
            throw new RuntimeException("You have already reviewed this trip. Please update your existing review.");
        }

        Review review = Review.builder()
                .user(user)
                .trip(trip)
                .rating(request.getRating())
                .text(request.getText())
                .build();

        Review savedReview = reviewRepository.save(review);

        // Update trip's average rating
        trip.updateAverageRating();
        tripRepository.save(trip);

        return mapToDto(savedReview);
    }

    @Override
    @Transactional
    public ReviewDto updateReview(User user, Long tripId, Long reviewId, ReviewRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found with id: " + reviewId));

        // Check if user is the author of the review
        if (!review.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You don't have permission to update this review");
        }

        // Check if review is for the specified trip
        if (!review.getTrip().getId().equals(tripId)) {
            throw new RuntimeException("Review does not belong to the specified trip");
        }

        review.setRating(request.getRating());
        review.setText(request.getText());

        Review updatedReview = reviewRepository.save(review);

        // Update trip's average rating
        trip.updateAverageRating();
        tripRepository.save(trip);

        return mapToDto(updatedReview);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId, User user) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found with id: " + reviewId));

        // Check if user is the author of the review or has admin role
        if (!review.getUser().getId().equals(user.getId()) && !user.getRole().toString().equals("ADMIN")) {
            throw new AccessDeniedException("You don't have permission to delete this review");
        }

        Trip trip = review.getTrip();

        reviewRepository.delete(review);

        // Update trip's average rating
        trip.updateAverageRating();
        tripRepository.save(trip);
    }

    @Override
    public List<ReviewDto> getReviewsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return reviewRepository.findByUser(user)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ReviewDto> getReviewsByTripId(Long tripId, Pageable pageable) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        return reviewRepository.findByTrip(trip, pageable)
                .map(this::mapToDto);
    }

    @Override
    public Page<ReviewDto> getReviewsByUserId(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return reviewRepository.findByUser(user, pageable)
                .map(this::mapToDto);
    }

    private ReviewDto mapToDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .userId(review.getUser().getId())
                .userName(review.getUser().getFullName())
                .userProfileImage(review.getUser().getProfilePhotoUrl())
                .userBio(review.getUser().getBio())
                .tripId(review.getTrip().getId())
                .tripTitle(review.getTrip().getTitle())
                .rating(review.getRating())
                .text(review.getText())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}