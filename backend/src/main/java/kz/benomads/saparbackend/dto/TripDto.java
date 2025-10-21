package kz.benomads.saparbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripDto {
    private Long id;
    private String title;
    private String description;
    private String location;
    private String duration;
    private String difficulty;
    private Double price;
    private Integer capacity;
    private String image;
    private Double averageRating;
    private String additionalInfo;
    private String requiredItems;
    private List<String> additionalImages;
    private String tripLeader;
    private Boolean isFavorite;
    private Boolean isSubscribed;
    private Integer reviewCount;
}