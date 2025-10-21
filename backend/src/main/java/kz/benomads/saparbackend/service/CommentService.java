package kz.benomads.saparbackend.service;

import kz.benomads.saparbackend.dto.CommentDto;
import kz.benomads.saparbackend.dto.CommentRequest;
import kz.benomads.saparbackend.entity.User;

import java.util.List;

public interface CommentService {
    List<CommentDto> getCommentsByTripId(Long tripId);
    CommentDto addComment(User user, Long tripId, CommentRequest request);
    CommentDto getCommentById(Long commentId);
    void deleteComment(Long commentId, User user);
} 