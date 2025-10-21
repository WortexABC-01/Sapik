package kz.benomads.saparbackend.controller;

import kz.benomads.saparbackend.dto.BookingDto;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.service.BookingService;
import kz.benomads.saparbackend.service.TripService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/manager")
@PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
public class ManagerController {

    private final TripService tripService;
    private final BookingService bookingService;

    public ManagerController(TripService tripService, BookingService bookingService) {
        this.tripService = tripService;
        this.bookingService = bookingService;
    }


    @GetMapping("/trips")
    public ResponseEntity<?> getAllTrips() {
        try {
            List<Trip> trips = tripService.getAllTrips();
            return ResponseEntity.ok(trips);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/trips/create")
    public ResponseEntity<?> createTrip(@RequestBody Trip trip, @AuthenticationPrincipal User user) {
        try {
            Trip createdTrip = tripService.createTrip(trip, user);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTrip);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/trips/{tripId}/edit")
    public ResponseEntity<?> updateTrip(@PathVariable Long tripId, @RequestBody Trip tripData) {
        try {
            Trip updatedTrip = tripService.updateTrip(tripId, tripData, null);
            return ResponseEntity.ok(updatedTrip);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/trips/{tripId}/delete")
    public ResponseEntity<?> deleteTrip(@PathVariable Long tripId) {
        try {
            tripService.deleteTrip(tripId);
            return ResponseEntity.ok(Map.of("message", "Trip deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/trips/{tripId}/upload-image")
    public ResponseEntity<?> uploadMainImage(@PathVariable Long tripId, @RequestParam("image") MultipartFile image) {
        try {
            Trip updatedTrip = tripService.uploadMainImage(tripId, image);
            return ResponseEntity.ok(updatedTrip);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/trips/{tripId}/upload-additional-images")
    public ResponseEntity<?> uploadAdditionalImages(@PathVariable Long tripId, @RequestParam("images") List<MultipartFile> images) {
        try {
            Trip updatedTrip = tripService.uploadAdditionalImages(tripId, images);
            return ResponseEntity.ok(updatedTrip);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }



    @GetMapping("/bookings")
    public ResponseEntity<?> getAllBookings() {
        try {
            List<BookingDto> bookings = bookingService.getAllBookings();
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/bookings/{tripId}")
    public ResponseEntity<?> getBookingsByTripId(@PathVariable Long tripId) {
        try {
            List<BookingDto> bookings = bookingService.getBookingsByTripId(tripId);
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/bookings/{bookingId}/confirm")
    public ResponseEntity<?> confirmBooking(@PathVariable Long bookingId) {
        try {
            BookingDto booking = bookingService.confirmBooking(bookingId);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/bookings/{bookingId}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long bookingId) {
        try {
            BookingDto booking = bookingService.cancelBookingByAdmin(bookingId);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
} 