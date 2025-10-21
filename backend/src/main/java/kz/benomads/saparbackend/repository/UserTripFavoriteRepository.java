package kz.benomads.saparbackend.repository;

import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.UserTripFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserTripFavoriteRepository extends JpaRepository<UserTripFavorite, Long> {
    List<UserTripFavorite> findByUser(User user);
    List<UserTripFavorite> findByTrip(Trip trip);
    Optional<UserTripFavorite> findByUserAndTrip(User user, Trip trip);
    boolean existsByUserAndTrip(User user, Trip trip);
    void deleteByUserAndTrip(User user, Trip trip);
} 