package kz.benomads.saparbackend.repository;

import kz.benomads.saparbackend.entity.Review;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByTrip(Trip trip);

    Page<Review> findByTrip(Trip trip, Pageable pageable);

    List<Review> findByUser(User user);

    Page<Review> findByUser(User user, Pageable pageable);

    Optional<Review> findByUserAndTrip(User user, Trip trip);

    Optional<Review> findByUserIdAndTripId(Long userId, Long tripId);

    boolean existsByUserAndTrip(User user, Trip trip);
}