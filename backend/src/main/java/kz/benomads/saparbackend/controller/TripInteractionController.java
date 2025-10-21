package kz.benomads.saparbackend.controller;

import kz.benomads.saparbackend.dto.*;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.service.BookingService;
import kz.benomads.saparbackend.service.CommentService;
import kz.benomads.saparbackend.service.ReviewService;
import kz.benomads.saparbackend.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/trips")
public class TripInteractionController {

    private final CommentService commentService;
    private final ReviewService reviewService;
    private final UserService userService;
    private final BookingService bookingService;

    public TripInteractionController(CommentService commentService,
                                     ReviewService reviewService,
                                     UserService userService,
                                     BookingService bookingService) {
        this.commentService = commentService;
        this.reviewService = reviewService;
        this.userService = userService;
        this.bookingService = bookingService;
    }

    // Comments endpoints
    @GetMapping("/{tripId}/comments")
    public ResponseEntity<List<CommentDto>> getComments(@PathVariable Long tripId) {
        return ResponseEntity.ok(commentService.getCommentsByTripId(tripId));
    }

    @PostMapping("/{tripId}/comments")
    public ResponseEntity<CommentDto> addComment(
            @PathVariable Long tripId,
            @RequestBody CommentRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.addComment(user, tripId, request));
    }


    @GetMapping("/{tripId}/reviews")
    public ResponseEntity<List<ReviewDto>> getReviews(@PathVariable Long tripId) {
        return ResponseEntity.ok(reviewService.getReviewsByTripId(tripId));
    }


    @GetMapping("/{tripId}/reviews/user")
    public ResponseEntity<ReviewDto> getUserReview(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            ReviewDto review = reviewService.getUserReviewForTrip(user, tripId);
            return ResponseEntity.ok(review);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }


    @GetMapping("/reviews/user/{userId}")
    public ResponseEntity<List<ReviewDto>> getUserReviews(@PathVariable Long userId) {
        return ResponseEntity.ok(reviewService.getReviewsByUserId(userId));
    }

    @PostMapping("/{tripId}/reviews")
    public ResponseEntity<ReviewDto> submitReview(
            @PathVariable Long tripId,
            @RequestBody ReviewRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.submitReview(user, tripId, request));
    }

    @PutMapping("/{tripId}/reviews/{reviewId}")
    public ResponseEntity<ReviewDto> updateReview(
            @PathVariable Long tripId,
            @PathVariable Long reviewId,
            @RequestBody ReviewRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(reviewService.updateReview(user, tripId, reviewId, request));
    }


    @GetMapping("/{tripId}/reviews/paged")
    public ResponseEntity<Page<ReviewDto>> getPagedReviews(
            @PathVariable Long tripId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort) {

        String sortField = sort[0];
        String sortDirection = (sort.length > 1) ? sort[1] : "asc";

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromString(sortDirection),
                sortField
        );

        return ResponseEntity.ok(reviewService.getReviewsByTripId(tripId, pageable));
    }


    @GetMapping("/reviews/user/{userId}/paged")
    public ResponseEntity<Page<ReviewDto>> getPagedUserReviews(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort) {

        // Convert sort parameters to Pageable object
        String sortField = sort[0];
        String sortDirection = (sort.length > 1) ? sort[1] : "asc";

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromString(sortDirection),
                sortField
        );

        return ResponseEntity.ok(reviewService.getReviewsByUserId(userId, pageable));
    }

    @GetMapping("/{tripId}/subscription")
    public ResponseEntity<Map<String, Object>> checkSubscription(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            boolean isSubscribed = userService.isTripSubscribed(user, tripId);
            return ResponseEntity.ok(Map.of(
                    "subscribed", isSubscribed,
                    "message", "This endpoint is deprecated. Use /api/v1/trips/{tripId}/booking-status instead."
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/{tripId}/subscription")
    public ResponseEntity<Map<String, Object>> subscribeToTrip(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {

            BookingDto booking = bookingService.createBooking(user, tripId);

            return ResponseEntity.ok(Map.of(
                    "message", "Successfully subscribed to trip. This endpoint is deprecated. Use /api/v1/trips/{tripId}/book instead.",
                    "subscribed", true,
                    "bookingId", booking.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{tripId}/subscription")
    public ResponseEntity<Map<String, Object>> unsubscribeFromTrip(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            userService.unsubscribeFromTrip(user, tripId);

            List<BookingDto> userBookings = bookingService.getUserBookings(user);
            userBookings.stream()
                    .filter(b -> b.getTripId().equals(tripId) && !b.getStatus().equals("CANCELLED"))
                    .forEach(b -> bookingService.cancelBooking(b.getId(), user));

            return ResponseEntity.ok(Map.of(
                    "message", "Successfully unsubscribed from trip. This endpoint is deprecated. Use /api/v1/trips/{tripId}/cancel instead.",
                    "subscribed", false
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{tripId}/favorite")
    public ResponseEntity<Map<String, Boolean>> checkFavorite(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            boolean isFavorite = userService.isTripFavorite(user, tripId);
            return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PutMapping("/{tripId}/favorite")
    public ResponseEntity<Map<String, Object>> addToFavorites(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            userService.addFavoriteTrip(user, tripId);
            return ResponseEntity.ok(Map.of(
                    "message", "Trip added to favorites",
                    "isFavorite", true
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{tripId}/favorite")
    public ResponseEntity<Map<String, Object>> removeFromFavorites(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            userService.removeFavoriteTrip(user, tripId);
            return ResponseEntity.ok(Map.of(
                    "message", "Trip removed from favorites",
                    "isFavorite", false
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}