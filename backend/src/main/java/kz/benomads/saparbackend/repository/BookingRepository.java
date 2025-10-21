package kz.benomads.saparbackend.repository;

import kz.benomads.saparbackend.entity.Booking;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser(User user);
    List<Booking> findByTrip(Trip trip);
    List<Booking> findByStatus(Booking.BookingStatus status);
    List<Booking> findTop5ByOrderByCreatedAtDesc();
    List<Booking> findByUserAndTrip(User user, Trip trip);
    long countByStatus(Booking.BookingStatus status);
} 