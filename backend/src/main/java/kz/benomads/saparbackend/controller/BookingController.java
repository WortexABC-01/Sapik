package kz.benomads.saparbackend.controller;

import kz.benomads.saparbackend.dto.BookingDto;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @GetMapping
    public ResponseEntity<List<BookingDto>> getUserBookings(@AuthenticationPrincipal User user) {
        List<BookingDto> bookings = bookingService.getUserBookings(user);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> getBookingById(@PathVariable Long id, @AuthenticationPrincipal User user) {
        BookingDto booking = bookingService.getBookingById(id, user);
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/trip/{tripId}")
    public ResponseEntity<BookingDto> createBooking(@PathVariable Long tripId, @AuthenticationPrincipal User user) {
        BookingDto booking = bookingService.createBooking(user, tripId);
        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancelBooking(@PathVariable Long id, @AuthenticationPrincipal User user) {
        bookingService.cancelBooking(id, user);
        return ResponseEntity.ok(Map.of("message", "Booking successfully cancelled"));
    }
} 