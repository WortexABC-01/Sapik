package kz.benomads.saparbackend.repository;

import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.UserTripSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserTripSubscriptionRepository extends JpaRepository<UserTripSubscription, Long> {
    List<UserTripSubscription> findByUser(User user);
    List<UserTripSubscription> findByTrip(Trip trip);
    Optional<UserTripSubscription> findByUserAndTrip(User user, Trip trip);
    boolean existsByUserAndTrip(User user, Trip trip);
} 