package kz.benomads.saparbackend.service.impl;

import kz.benomads.saparbackend.dto.BookingDto;
import kz.benomads.saparbackend.entity.Booking;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.entity.UserTripSubscription;
import kz.benomads.saparbackend.repository.BookingRepository;
import kz.benomads.saparbackend.repository.TripRepository;
import kz.benomads.saparbackend.repository.UserTripSubscriptionRepository;
import kz.benomads.saparbackend.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private TripRepository tripRepository;
    
    @Autowired
    private UserTripSubscriptionRepository subscriptionRepository;
    
    @Override
    @Transactional
    public BookingDto createBooking(User user, Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        
        // Create booking
        Booking booking = Booking.builder()
                .user(user)
                .trip(trip)
                .status(Booking.BookingStatus.PENDING)
                .amount(trip.getPrice())
                .createdAt(LocalDateTime.now())
                .build();
        
        Booking savedBooking = bookingRepository.save(booking);
        
        // Also create or update subscription
        UserTripSubscription subscription = subscriptionRepository.findByUserAndTrip(user, trip)
                .orElse(UserTripSubscription.builder()
                        .user(user)
                        .trip(trip)
                        .build());
        
        // Set status to ACTIVE
        subscription.setStatus(UserTripSubscription.SubscriptionStatus.ACTIVE);
        subscriptionRepository.save(subscription);
        
        return mapToDto(savedBooking);
    }

    @Override
    public List<BookingDto> getUserBookings(User user) {
        List<Booking> bookings = bookingRepository.findByUser(user);
        return bookings.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public BookingDto getBookingById(Long id, User user) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        
        // Check if the booking belongs to the user unless they're an admin
        if (!booking.getUser().getId().equals(user.getId()) && !user.getRole().toString().equals("ADMIN")) {
            throw new AccessDeniedException("You don't have permission to view this booking");
        }
        
        return mapToDto(booking);
    }

    @Override
    @Transactional
    public void cancelBooking(Long id, User user) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        
        // Check if the booking belongs to the user unless they're an admin
        if (!booking.getUser().getId().equals(user.getId()) && !user.getRole().toString().equals("ADMIN")) {
            throw new AccessDeniedException("You don't have permission to cancel this booking");
        }
        
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        
        // Also update subscription status
        UserTripSubscription subscription = subscriptionRepository.findByUserAndTrip(user, booking.getTrip())
                .orElse(null);
        
        if (subscription != null) {
            subscription.setStatus(UserTripSubscription.SubscriptionStatus.CANCELLED);
            subscriptionRepository.save(subscription);
        }
    }

    @Override
    public List<BookingDto> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();
        return bookings.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookingDto updateBookingStatus(Long id, String status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        
        try {
            Booking.BookingStatus newStatus = Booking.BookingStatus.valueOf(status.toUpperCase());
            booking.setStatus(newStatus);
            Booking updatedBooking = bookingRepository.save(booking);
            return mapToDto(updatedBooking);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid booking status: " + status);
        }
    }

    @Override
    public long getBookingCount() {
        return bookingRepository.count();
    }

    @Override
    public double getTotalRevenue() {
        // Only confirmed bookings count toward revenue
        List<Booking> confirmedBookings = bookingRepository.findByStatus(Booking.BookingStatus.CONFIRMED);
        return confirmedBookings.stream()
                .mapToDouble(Booking::getAmount)
                .sum();
    }

    @Override
    public List<BookingDto> getRecentBookings(int limit) {
        List<Booking> recentBookings = bookingRepository.findTop5ByOrderByCreatedAtDesc();
        return recentBookings.stream()
                .limit(limit)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDto> getBookingsByTripId(Long tripId) {
        return List.of();
    }

    @Override
    public BookingDto confirmBooking(Long id) {
        return null;
    }

    @Override
    public BookingDto cancelBookingByAdmin(Long id) {
        return null;
    }


    private BookingDto mapToDto(Booking booking) {
        return BookingDto.builder()
                .id(booking.getId())
                .userId(booking.getUser().getId())
                .userName(booking.getUser().getFullName())
                .tripId(booking.getTrip().getId())
                .tripTitle(booking.getTrip().getTitle())
                .status(booking.getStatus().toString())
                .amount(booking.getAmount())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
