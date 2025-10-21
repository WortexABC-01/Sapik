package kz.benomads.saparbackend.service.impl;

import kz.benomads.saparbackend.dto.CommentDto;
import kz.benomads.saparbackend.dto.CommentRequest;
import kz.benomads.saparbackend.entity.Comment;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.repository.CommentRepository;
import kz.benomads.saparbackend.repository.TripRepository;
import kz.benomads.saparbackend.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private TripRepository tripRepository;
    
    @Override
    public List<CommentDto> getCommentsByTripId(Long tripId) {
        return commentRepository.findByTripIdOrderByCreatedAtDesc(tripId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public CommentDto addComment(User user, Long tripId, CommentRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        
        Comment comment = Comment.builder()
                .user(user)
                .trip(trip)
                .text(request.getText())
                .build();
        
        Comment savedComment = commentRepository.save(comment);
        
        return mapToDto(savedComment);
    }
    
    @Override
    public CommentDto getCommentById(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found with id: " + commentId));
        
        return mapToDto(comment);
    }
    
    @Override
    @Transactional
    public void deleteComment(Long commentId, User user) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found with id: " + commentId));
        
        // Check if user is the author of the comment or has admin role
        if (!comment.getUser().getId().equals(user.getId()) && !user.getRole().toString().equals("ADMIN")) {
            throw new AccessDeniedException("You don't have permission to delete this comment");
        }
        
        commentRepository.delete(comment);
    }
    
    private CommentDto mapToDto(Comment comment) {
        return CommentDto.builder()
                .id(comment.getId())
                .userId(comment.getUser().getId())
                .userName(comment.getUser().getFullName())
                .tripId(comment.getTrip().getId())
                .text(comment.getText())
                .createdAt(comment.getCreatedAt())
                .build();
    }
} 