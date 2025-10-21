package kz.benomads.saparbackend.repository;

import kz.benomads.saparbackend.entity.Comment;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTrip(Trip trip);
    List<Comment> findByTripOrderByCreatedAtDesc(Trip trip);
    List<Comment> findByUser(User user);
    List<Comment> findByTripIdOrderByCreatedAtDesc(Long tripId);
} 