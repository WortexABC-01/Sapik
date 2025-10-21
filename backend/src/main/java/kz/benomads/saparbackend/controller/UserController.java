package kz.benomads.saparbackend.controller;

import kz.benomads.saparbackend.dto.BookingDto;
import kz.benomads.saparbackend.dto.ReviewDto;
import kz.benomads.saparbackend.dto.UserProfileUpdateRequest;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.entity.UserTripFavorite;
import kz.benomads.saparbackend.entity.UserTripSubscription;
import kz.benomads.saparbackend.service.BookingService;
import kz.benomads.saparbackend.service.ReviewService;
import kz.benomads.saparbackend.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    public UserController(UserService userService,
                          BookingService bookingService,
                          ReviewService reviewService) {
        this.userService = userService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal User user) {
        try {
            return ResponseEntity.ok(userService.getProfile(user));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@AuthenticationPrincipal User user, @RequestBody UserProfileUpdateRequest profileData) {
        try {
            return ResponseEntity.ok(userService.updateProfile(user, profileData));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @PostMapping("/profile/photo")
    public ResponseEntity<?> uploadProfilePhoto(@AuthenticationPrincipal User user, @RequestParam("photo") MultipartFile photo) {
        try {
            String photoUrl = userService.uploadProfilePhoto(user, photo);
            return ResponseEntity.ok(Map.of(
                "photoUrl", photoUrl,
                "message", "Photo uploaded successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // Favorite trips endpoints
    @GetMapping("/favorite-trips")
    public ResponseEntity<?> getFavoriteTrips(@AuthenticationPrincipal User user) {
        try {
            List<Trip> favoriteTrips = userService.getFavoriteTrips(user);
            return ResponseEntity.ok(favoriteTrips);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
    
    @PostMapping("/favorite-trips/{tripId}")
    public ResponseEntity<?> addFavoriteTrip(@AuthenticationPrincipal User user, @PathVariable Long tripId) {
        try {
            UserTripFavorite favorite = userService.addFavoriteTrip(user, tripId);
            return ResponseEntity.ok(Map.of(
                "message", "Trip added to favorites",
                "favoriteId", favorite.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
    
    @DeleteMapping("/favorite-trips/{tripId}")
    public ResponseEntity<?> removeFavoriteTrip(@AuthenticationPrincipal User user, @PathVariable Long tripId) {
        try {
            userService.removeFavoriteTrip(user, tripId);
            return ResponseEntity.ok(Map.of("message", "Trip removed from favorites"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
    
    @GetMapping("/favorite-trips/{tripId}/check")
    public ResponseEntity<?> isTripFavorite(@AuthenticationPrincipal User user, @PathVariable Long tripId) {
        try {
            boolean isFavorite = userService.isTripFavorite(user, tripId);
            return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @GetMapping("/subscribed-trips")
    public ResponseEntity<?> getSubscribedTrips(@AuthenticationPrincipal User user) {
        try {
            List<Trip> subscribedTrips = userService.getSubscribedTrips(user);
            return ResponseEntity.ok(subscribedTrips);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
    
    @PostMapping("/subscribe-trip/{tripId}")
    public ResponseEntity<?> subscribeToTrip(@AuthenticationPrincipal User user, @PathVariable Long tripId) {
        try {
            BookingDto booking = bookingService.createBooking(user, tripId);
            return ResponseEntity.ok(Map.of(
                "message", "Successfully subscribed to trip. This endpoint is deprecated. Use /api/v1/trips/{tripId}/book instead.",
                "bookingId", booking.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
    
    @PostMapping("/unsubscribe-trip/{tripId}")
    public ResponseEntity<?> unsubscribeFromTrip(@AuthenticationPrincipal User user, @PathVariable Long tripId) {
        try {
            UserTripSubscription subscription = userService.unsubscribeFromTrip(user, tripId);
            
            List<BookingDto> userBookings = bookingService.getUserBookings(user);
            userBookings.stream()
                    .filter(b -> b.getTripId().equals(tripId) && !b.getStatus().equals("CANCELLED"))
                    .forEach(b -> bookingService.cancelBooking(b.getId(), user));
            
            return ResponseEntity.ok(Map.of(
                "message", "Successfully unsubscribed from trip. This endpoint is deprecated. Use /api/v1/trips/{tripId}/cancel instead.",
                "status", subscription.getStatus()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
    
    @GetMapping("/subscribed-trips/{tripId}/check")
    public ResponseEntity<?> isTripSubscribed(@AuthenticationPrincipal User user, @PathVariable Long tripId) {
        try {
            boolean isSubscribed = userService.isTripSubscribed(user, tripId);
            return ResponseEntity.ok(Map.of(
                "isSubscribed", isSubscribed,
                "message", "This endpoint is deprecated. Use /api/v1/trips/{tripId}/booking-status instead."
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }


    @GetMapping("/my-reviews")
    public ResponseEntity<?> getMyReviews(@AuthenticationPrincipal User user) {
        try {
            List<ReviewDto> reviews = reviewService.getReviewsByUserId(user.getId());
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }


    @GetMapping("/my-reviews/paged")
    public ResponseEntity<?> getMyPagedReviews(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort) {
        try {
            String sortField = sort[0];
            String sortDirection = (sort.length > 1) ? sort[1] : "asc";
            
            Pageable pageable = PageRequest.of(
                page, 
                size, 
                Sort.Direction.fromString(sortDirection), 
                sortField
            );
            
            Page<ReviewDto> reviews = reviewService.getReviewsByUserId(user.getId(), pageable);
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
}