package kz.benomads.saparbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDto {
    private Long id;
    private Long userId;
    private String userName;
    private String userProfileImage;
    private String userBio;
    private Long tripId;
    private String tripTitle;
    private Integer rating;
    private String text;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}