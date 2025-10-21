package kz.benomads.saparbackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "trips")
@Getter @Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String location;
    private String duration;
    private String difficulty;
    private double price;

    // Changed from base64 string to image URL path
    // Will store path to file in '/uploads/trips/' directory
    private String image;
    
    @Column(name = "average_rating")
    private Double averageRating;
    
    // New fields for enhanced trip details
    private Integer capacity;
    
    @Column(length = 1000)
    private String requiredItems;
    
    @Column(length = 1000)
    private String additionalInfo;
    
    // Simple text field for trip leader information
    @Column(name = "trip_leader", length = 500)
    private String tripLeader;
    
    // Reference to the user who is the leader (kept for database relationships)
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leader_id")
    private User leaderUser;
    
    @ElementCollection
    @CollectionTable(name = "trip_images", joinColumns = @JoinColumn(name = "trip_id"))
    @Column(name = "image_url")
    private List<String> additionalImages = new ArrayList<>();
    
    @Transient
    private Boolean isFavorite;
    
    @JsonIgnore
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserTripFavorite> favoritedByUsers;
    
    @JsonIgnore
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserTripSubscription> subscribedByUsers;
    
    @JsonIgnore
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();
    
    @JsonIgnore
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();
    
    public void updateAverageRating() {
        if (reviews == null || reviews.isEmpty()) {
            this.averageRating = null;
            return;
        }
        
        double sum = 0;
        for (Review review : reviews) {
            sum += review.getRating();
        }
        
        this.averageRating = sum / reviews.size();
    }
}
