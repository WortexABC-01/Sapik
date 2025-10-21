package kz.benomads.saparbackend.service;

import kz.benomads.saparbackend.entity.Review;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.repository.ReviewRepository;
import kz.benomads.saparbackend.repository.TripRepository;
import kz.benomads.saparbackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TripService {

    private final String UPLOAD_DIR;

    @Autowired
    private TripRepository tripRepository;
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private UserRepository userRepository;

    public TripService() {
        // Use absolute path instead of relative path
        UPLOAD_DIR = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "trips";
        
        // Create upload directory if it doesn't exist
        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    // Get all trips
    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }

    // Get trip by ID
    public Trip getTripById(Long id) {
        return tripRepository.findById(id).orElseThrow(() -> new RuntimeException("Trip not found"));
    }

    // Create a new trip (backward compatibility method)
    public Trip createTrip(Trip trip) {
        // Simply save the trip with the provided leader text
        return tripRepository.save(trip);
    }

    // Create a new trip with user reference
    @Transactional
    public Trip createTrip(Trip trip, User creator) {
        // If no leader information is provided, use the creator's name
        if (trip.getTripLeader() == null || trip.getTripLeader().isEmpty()) {
            trip.setTripLeader(creator.getFullName() + " (автор)");
        }
        
        // Always set the leader user for database relationships
        trip.setLeaderUser(creator);
        
        return tripRepository.save(trip);
    }

    // Update an existing trip (backward compatibility method)
    @Transactional
    public Trip updateTrip(Long id, Trip tripData) {
        Trip existingTrip = tripRepository.findById(id).orElseThrow(() -> new RuntimeException("Trip not found"));
        existingTrip.setTitle(tripData.getTitle());
        existingTrip.setDescription(tripData.getDescription());
        existingTrip.setLocation(tripData.getLocation());
        existingTrip.setDuration(tripData.getDuration());
        existingTrip.setDifficulty(tripData.getDifficulty());
        existingTrip.setPrice(tripData.getPrice());
        existingTrip.setImage(tripData.getImage());
        
        // Update new fields
        existingTrip.setCapacity(tripData.getCapacity());
        existingTrip.setRequiredItems(tripData.getRequiredItems());
        existingTrip.setAdditionalInfo(tripData.getAdditionalInfo());
        
        // Update leader text if provided
        if (tripData.getTripLeader() != null) {
            existingTrip.setTripLeader(tripData.getTripLeader());
        }
        
        // Handle additional images
        if (tripData.getAdditionalImages() != null) {
            existingTrip.setAdditionalImages(tripData.getAdditionalImages());
        }
        
        // Keep existing ratings and relationships
        existingTrip.setAverageRating(tripData.getAverageRating() != null ? 
                tripData.getAverageRating() : existingTrip.getAverageRating());
        
        return tripRepository.save(existingTrip);
    }

    // Update an existing trip with user reference
    @Transactional
    public Trip updateTrip(Long id, Trip tripData, User updater) {
        Trip existingTrip = tripRepository.findById(id).orElseThrow(() -> new RuntimeException("Trip not found"));
        existingTrip.setTitle(tripData.getTitle());
        existingTrip.setDescription(tripData.getDescription());
        existingTrip.setLocation(tripData.getLocation());
        existingTrip.setDuration(tripData.getDuration());
        existingTrip.setDifficulty(tripData.getDifficulty());
        existingTrip.setPrice(tripData.getPrice());
        existingTrip.setImage(tripData.getImage());
        
        // Update new fields
        existingTrip.setCapacity(tripData.getCapacity());
        existingTrip.setRequiredItems(tripData.getRequiredItems());
        existingTrip.setAdditionalInfo(tripData.getAdditionalInfo());
        
        // Update leader text if provided
        if (tripData.getTripLeader() != null && !tripData.getTripLeader().isEmpty()) {
            existingTrip.setTripLeader(tripData.getTripLeader());
        } else {
            // If no leader text is provided, use the updater's name
            existingTrip.setTripLeader(updater.getFullName() + " (редактор)");
        }
        
        // Always update the leader user reference for database relationships
        existingTrip.setLeaderUser(updater);
        
        // Handle additional images
        if (tripData.getAdditionalImages() != null) {
            existingTrip.setAdditionalImages(tripData.getAdditionalImages());
        }
        
        // Keep existing ratings and relationships
        existingTrip.setAverageRating(tripData.getAverageRating() != null ? 
                tripData.getAverageRating() : existingTrip.getAverageRating());
        
        return tripRepository.save(existingTrip);
    }

    @Transactional
    public void deleteTrip(Long id) {
        Trip trip = getTripById(id);
        
        // Delete main image file if it exists
        if (trip.getImage() != null && trip.getImage().startsWith("/uploads/trips/")) {
            try {
                // Get the filename from the path
                String filename = trip.getImage().substring("/uploads/trips/".length());
                Path filePath = Paths.get(UPLOAD_DIR, filename);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                // Log the error but continue with deletion
                System.err.println("Error deleting image file: " + e.getMessage());
            }
        }
        
        // Delete additional image files
        if (trip.getAdditionalImages() != null) {
            for (String imagePath : trip.getAdditionalImages()) {
                if (imagePath.startsWith("/uploads/trips/")) {
                    try {
                        // Get the filename from the path
                        String filename = imagePath.substring("/uploads/trips/".length());
                        Path filePath = Paths.get(UPLOAD_DIR, filename);
                        Files.deleteIfExists(filePath);
                    } catch (IOException e) {
                        // Log the error but continue with deletion
                        System.err.println("Error deleting additional image file: " + e.getMessage());
                    }
                }
            }
        }
        
        tripRepository.deleteById(id);
    }
    
    // Upload main image for a trip
    public Trip uploadMainImage(Long tripId, MultipartFile image) throws IOException {
        Trip trip = getTripById(tripId);
        
        // Delete existing image file if it exists
        if (trip.getImage() != null && trip.getImage().startsWith("/uploads/trips/")) {
            try {
                // Get the filename from the path
                String filename = trip.getImage().substring("/uploads/trips/".length());
                Path filePath = Paths.get(UPLOAD_DIR, filename);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                // Log the error but continue
                System.err.println("Error deleting old image file: " + e.getMessage());
            }
        }
        
        // Create the directory if it doesn't exist
        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new RuntimeException("Failed to create directory for uploads: " + UPLOAD_DIR);
            }
        }
        
        // Generate a unique filename including tripId to help with organization
        String fileName = tripId + "_main_" + UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
        
        try {
            // Save the file locally
            Path filePath = Paths.get(UPLOAD_DIR, fileName);
            Files.createDirectories(filePath.getParent()); // Ensure parent directories exist
            image.transferTo(filePath.toFile());
            
            // Update the trip entity with the web-accessible URL
            String imageUrl = "/uploads/trips/" + fileName;
            trip.setImage(imageUrl);
            
            return tripRepository.save(trip);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store trip image file: " + e.getMessage(), e);
        }
    }
    
    // Upload additional images for a trip
    @Transactional
    public Trip uploadAdditionalImages(Long tripId, List<MultipartFile> images) throws IOException {
        Trip trip = getTripById(tripId);
        
        // Initialize the list if it's null
        if (trip.getAdditionalImages() == null) {
            trip.setAdditionalImages(new ArrayList<>());
        }
        
        // Create the directory if it doesn't exist
        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new RuntimeException("Failed to create directory for uploads: " + UPLOAD_DIR);
            }
        }
        
        // Process each image
        for (MultipartFile image : images) {
            // Generate a unique filename including tripId to help with organization
            String fileName = tripId + "_additional_" + UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            
            try {
                // Save the file locally
                Path filePath = Paths.get(UPLOAD_DIR, fileName);
                Files.createDirectories(filePath.getParent()); // Ensure parent directories exist
                image.transferTo(filePath.toFile());
                
                // Add to the additional images list
                String imageUrl = "/uploads/trips/" + fileName;
                trip.getAdditionalImages().add(imageUrl);
            } catch (IOException e) {
                throw new RuntimeException("Failed to store additional image file: " + e.getMessage(), e);
            }
        }
        
        return tripRepository.save(trip);
    }
    
    // Remove an additional image
    @Transactional
    public Trip removeAdditionalImage(Long tripId, int imageIndex) {
        Trip trip = getTripById(tripId);
        
        if (trip.getAdditionalImages() == null || imageIndex < 0 || imageIndex >= trip.getAdditionalImages().size()) {
            throw new RuntimeException("Invalid image index");
        }
        
        // Get the image URL to remove
        String imageUrl = trip.getAdditionalImages().get(imageIndex);
        
        // Remove from database
        trip.getAdditionalImages().remove(imageIndex);
        trip = tripRepository.save(trip);
        
        // Delete the file if it exists and is a local file
        if (imageUrl.startsWith("/uploads/trips/")) {
            try {
                // Get the filename from the path
                String filename = imageUrl.substring("/uploads/trips/".length());
                Path filePath = Paths.get(UPLOAD_DIR, filename);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                // Log the error but continue
                System.err.println("Error deleting image file: " + e.getMessage());
            }
        }
        
        return trip;
    }
    
    // Calculate and update average rating for a trip
    @Transactional
    public void updateAverageRating(Long tripId) {
        Trip trip = getTripById(tripId);
        List<Review> reviews = reviewRepository.findByTrip(trip);
        
        if (reviews.isEmpty()) {
            trip.setAverageRating(null);
        } else {
            double sum = 0;
            for (Review review : reviews) {
                sum += review.getRating();
            }
            trip.setAverageRating(sum / reviews.size());
        }
        
        tripRepository.save(trip);
    }
    
    // Get the average rating for a trip
    public Double getAverageRating(Long tripId) {
        Trip trip = getTripById(tripId);
        return trip.getAverageRating();
    }
    
    // Get total count of trips
    public long getTripCount() {
        return tripRepository.count();
    }
    
    // Get featured trips (top rated)
    public List<Trip> getFeaturedTrips(int limit) {
        return tripRepository.findByAverageRatingNotNullOrderByAverageRatingDesc(limit);
    }
}
