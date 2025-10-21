package kz.benomads.saparbackend.repository;

import kz.benomads.saparbackend.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {
    
    @Query(value = "SELECT * FROM trips WHERE average_rating IS NOT NULL ORDER BY average_rating DESC LIMIT :limit", nativeQuery = true)
    List<Trip> findByAverageRatingNotNullOrderByAverageRatingDesc(@Param("limit") int limit);
}