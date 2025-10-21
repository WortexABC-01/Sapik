package kz.benomads.saparbackend.controller;

import kz.benomads.saparbackend.dto.BookingDto;
import kz.benomads.saparbackend.dto.TripDto;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.entity.UserTripSubscription;
import kz.benomads.saparbackend.mapper.TripMapper;
import kz.benomads.saparbackend.service.BookingService;
import kz.benomads.saparbackend.service.TripService;
import kz.benomads.saparbackend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/trips")
public class TripController {

    private final TripService tripService;
    private final UserService userService;
    private final BookingService bookingService;
    private final TripMapper tripMapper;

    public TripController(TripService tripService,
                          UserService userService,
                          BookingService bookingService,
                          TripMapper tripMapper) {
        this.tripService = tripService;
        this.userService = userService;
        this.bookingService = bookingService;
        this.tripMapper = tripMapper;
    }

    @PostMapping
    public ResponseEntity<TripDto> createTrip(
            @RequestBody Trip trip,
            @AuthenticationPrincipal User user) {
        Trip createdTrip = tripService.createTrip(trip, user);
        return ResponseEntity.ok(tripMapper.mapToDto(createdTrip));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TripDto> updateTrip(
            @PathVariable Long id,
            @RequestBody Trip tripData,
            @AuthenticationPrincipal User user) {
        Trip updatedTrip = tripService.updateTrip(id, tripData, user);
        return ResponseEntity.ok(tripMapper.mapToDto(updatedTrip));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTrip(@PathVariable Long id) {
        tripService.deleteTrip(id);
        return ResponseEntity.ok("Trip deleted successfully");
    }

    // Get all trips
    @GetMapping
    public ResponseEntity<List<TripDto>> getAllTrips(@AuthenticationPrincipal User user) {
        List<Trip> trips = tripService.getAllTrips();
        
        List<TripDto> tripDtos = trips.stream()
                .map(trip -> {
                    // Set isFavorite flag if user is authenticated
                    if (user != null) {
                        try {
                            trip.setIsFavorite(userService.isTripFavorite(user, trip.getId()));
                        } catch (Exception e) {
                            trip.setIsFavorite(false);
                        }
                    } else {
                        trip.setIsFavorite(false);
                    }
                    
                    return tripMapper.mapToDto(trip, user);
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(tripDtos);
    }
    
    // Get featured trips (top rated)
    @GetMapping("/featured")
    public ResponseEntity<List<TripDto>> getFeaturedTrips(
            @RequestParam(defaultValue = "6") int limit,
            @AuthenticationPrincipal User user) {
        List<Trip> featuredTrips = tripService.getFeaturedTrips(limit);
        
        List<TripDto> tripDtos = featuredTrips.stream()
                .map(trip -> {
                    // Set isFavorite flag if user is authenticated
                    if (user != null) {
                        try {
                            trip.setIsFavorite(userService.isTripFavorite(user, trip.getId()));
                        } catch (Exception e) {
                            trip.setIsFavorite(false);
                        }
                    } else {
                        trip.setIsFavorite(false);
                    }
                    
                    return tripMapper.mapToDto(trip, user);
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(tripDtos);
    }

    // Get trip by ID
    @GetMapping("/{id}")
    public ResponseEntity<TripDto> getTripById(@PathVariable Long id, @AuthenticationPrincipal User user) {
        Trip trip = tripService.getTripById(id);
        
        // Set isFavorite flag if user is authenticated
        if (user != null) {
            try {
                trip.setIsFavorite(userService.isTripFavorite(user, trip.getId()));
            } catch (Exception e) {
                trip.setIsFavorite(false);
            }
        } else {
            trip.setIsFavorite(false);
        }
        
        TripDto tripDto = tripMapper.mapToDto(trip, user);
        return ResponseEntity.ok(tripDto);
    }


    
    // Upload main image for a trip
    @PostMapping("/{id}/upload-image")
    public ResponseEntity<TripDto> uploadMainImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image) throws IOException {
        Trip updatedTrip = tripService.uploadMainImage(id, image);
        return ResponseEntity.ok(tripMapper.mapToDto(updatedTrip));
    }
    
    // Upload additional images for a trip
    @PostMapping("/{id}/upload-additional-images")
    public ResponseEntity<TripDto> uploadAdditionalImages(
            @PathVariable Long id,
            @RequestParam("images") List<MultipartFile> images) throws IOException {
        Trip updatedTrip = tripService.uploadAdditionalImages(id, images);
        return ResponseEntity.ok(tripMapper.mapToDto(updatedTrip));
    }
    
    // Remove an additional image from a trip
    @DeleteMapping("/{tripId}/images/{imageUrl}")
    public ResponseEntity<Map<String, Object>> removeAdditionalImage(
            @PathVariable Long tripId,
            @PathVariable String imageUrl) {
        tripService.removeAdditionalImage(tripId, Integer.parseInt(imageUrl));
        return ResponseEntity.ok(Map.of(
            "message", "Image successfully removed",
            "success", true
        ));
    }
    
    // Unified endpoint for booking and subscribing to a trip
    @PostMapping("/{tripId}/book")
    public ResponseEntity<Map<String, Object>> bookTrip(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            // Create booking (this will also handle subscription)
            BookingDto booking = bookingService.createBooking(user, tripId);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Successfully booked trip",
                "bookingId", booking.getId(),
                "tripId", tripId,
                "isBooked", true
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{tripId}/cancel")
    public ResponseEntity<Map<String, Object>> cancelTrip(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            // Logic to cancel the booking and subscription
            UserTripSubscription subscription = userService.unsubscribeFromTrip(user, tripId);
            
            // Find and cancel any active bookings
            List<BookingDto> userBookings = bookingService.getUserBookings(user);
            userBookings.stream()
                    .filter(b -> b.getTripId().equals(tripId) && !b.getStatus().equals("CANCELLED"))
                    .forEach(b -> bookingService.cancelBooking(b.getId(), user));
            
            return ResponseEntity.ok(Map.of(
                "message", "Successfully cancelled trip",
                "isBooked", false
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{tripId}/booking-status")
    public ResponseEntity<Map<String, Object>> checkBookingStatus(
            @PathVariable Long tripId,
            @AuthenticationPrincipal User user) {
        try {
            boolean isBooked = userService.isTripSubscribed(user, tripId);
            return ResponseEntity.ok(Map.of("isBooked", isBooked));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}