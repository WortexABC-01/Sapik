package kz.benomads.saparbackend.service;

import kz.benomads.saparbackend.dto.BookingDto;
import kz.benomads.saparbackend.entity.User;

import java.util.List;

public interface BookingService {
    // User operations
    BookingDto createBooking(User user, Long tripId);

    List<BookingDto> getUserBookings(User user);

    BookingDto getBookingById(Long id, User user);

    void cancelBooking(Long id, User user);

    // Admin/Manager operations
    List<BookingDto> getAllBookings();

    BookingDto updateBookingStatus(Long id, String status);

    long getBookingCount();

    double getTotalRevenue();

    List<BookingDto> getRecentBookings(int limit);

    List<BookingDto> getBookingsByTripId(Long tripId);

    BookingDto confirmBooking(Long id);

    BookingDto cancelBookingByAdmin(Long id);
}