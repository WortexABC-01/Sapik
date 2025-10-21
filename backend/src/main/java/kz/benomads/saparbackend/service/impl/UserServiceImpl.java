package kz.benomads.saparbackend.service.impl;

import kz.benomads.saparbackend.dto.UserDto;
import kz.benomads.saparbackend.dto.UserProfileUpdateRequest;
import kz.benomads.saparbackend.entity.Role;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.entity.UserTripFavorite;
import kz.benomads.saparbackend.entity.UserTripSubscription;
import kz.benomads.saparbackend.mapper.UserDtoMapper;
import kz.benomads.saparbackend.repository.TripRepository;
import kz.benomads.saparbackend.repository.UserRepository;
import kz.benomads.saparbackend.repository.UserTripFavoriteRepository;
import kz.benomads.saparbackend.repository.UserTripSubscriptionRepository;
import kz.benomads.saparbackend.service.BookingService;
import kz.benomads.saparbackend.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final UserDtoMapper userDtoMapper;
    private final TripRepository tripRepository;
    private final UserTripFavoriteRepository favoriteRepository;
    private final UserTripSubscriptionRepository subscriptionRepository;
    private final BookingService bookingService;

    public UserServiceImpl(UserRepository repository,
                           UserDtoMapper userDtoMapper,
                           TripRepository tripRepository,
                           UserTripFavoriteRepository favoriteRepository,
                           UserTripSubscriptionRepository subscriptionRepository,
                           BookingService bookingService) {
        this.repository = repository;
        this.userDtoMapper = userDtoMapper;
        this.tripRepository = tripRepository;
        this.favoriteRepository = favoriteRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.bookingService = bookingService;
    }


    public User save(User user) {
        return repository.save(user);
    }



    public User create(User user) {
        if (repository.existsByEmail(user.getEmail()))
            throw new RuntimeException(
                    String.format("Пользователь с таким email - %s  уже существует", user.getEmail()));

        return save(user);
    }


    public UserDto getByFullName(String fullName) {
        var user = repository.findByFullName(fullName)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Пользователь с именем - %s не найден", fullName)));
        return userDtoMapper.apply(user);
    }


    public UserDto getByEmail(String email) {
        var user = repository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Пользователь с email - %s не найден", email)));
        return userDtoMapper.apply(user);
    }


    public UserDto getById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User id can not be null!");
        }
        User user = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Пользователь с id - %d не найден", id)));
        return userDtoMapper.apply(user);

    }


    public UserDto getCurrentUser() {
        // Получение имени пользователя из контекста Spring Security
        var email = SecurityContextHolder.getContext().getAuthentication().getName();
        return getByEmail(email);
    }

    public UserDto getProfile(User user) {
        return userDtoMapper.apply(user);
    }

    public User updateProfile(User user, UserProfileUpdateRequest profileData) {
        // Logic to update the user's profile
        user.setFullName(profileData.getFullName());
        user.setEmail(profileData.getEmail());
        user.setBio(profileData.getBio());
        // Save the updated user to the database
        return repository.save(user);
    }

    public String uploadProfilePhoto(User user, MultipartFile photo) {
        // Define the directory to store the uploaded photos
        String uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "profile_photos";

        // Create the directory if it doesn't exist
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new RuntimeException("Failed to create directory for uploads: " + uploadDir);
            }
        }

        // Construct the file name (e.g., "userId_filename.extension")
        String fileName = user.getId() + "_" + photo.getOriginalFilename();

        try {
            // Save the file locally
            Path filePath = Paths.get(uploadDir, fileName);
            photo.transferTo(filePath.toFile());

            // Update the user's profile photo URL in the database
            String photoUrl = "/uploads/profile_photos/" + fileName; // Web accessible URL
            user.setProfilePhotoUrl(photoUrl);
            // Save the user entity
            repository.save(user);

            return photoUrl;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }
    }

    @Override
    public List<Trip> getFavoriteTrips(User user) {
        return favoriteRepository.findByUser(user).stream()
                .map(UserTripFavorite::getTrip)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserTripFavorite addFavoriteTrip(User user, Long tripId) {
        // Check if trip exists
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        
        // Check if already in favorites
        if (favoriteRepository.existsByUserAndTrip(user, trip)) {
            throw new RuntimeException("Trip is already in favorites");
        }
        
        // Create new favorite entry
        UserTripFavorite favorite = UserTripFavorite.builder()
                .user(user)
                .trip(trip)
                .build();
        
        return favoriteRepository.save(favorite);
    }

    @Override
    @Transactional
    public void removeFavoriteTrip(User user, Long tripId) {
        // Check if trip exists
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        
        // Find and delete the favorite if it exists
        UserTripFavorite favorite = favoriteRepository.findByUserAndTrip(user, trip)
                .orElseThrow(() -> new RuntimeException("Trip is not in favorites"));
        
        favoriteRepository.delete(favorite);
    }

    @Override
    public boolean isTripFavorite(User user, Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        return favoriteRepository.existsByUserAndTrip(user, trip);
    }

    @Override
    public List<Trip> getSubscribedTrips(User user) {
        return subscriptionRepository.findByUser(user).stream()
                .filter(sub -> sub.getStatus() == UserTripSubscription.SubscriptionStatus.ACTIVE)
                .map(UserTripSubscription::getTrip)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserTripSubscription subscribeToTrip(User user, Long tripId) {
        // Instead of creating subscription directly, use BookingService
        // This will create both a booking and subscription
        bookingService.createBooking(user, tripId);
        
        // Return the subscription for API compatibility
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        
        return subscriptionRepository.findByUserAndTrip(user, trip)
                .orElseThrow(() -> new RuntimeException("Subscription not created"));
    }

    @Override
    @Transactional
    public UserTripSubscription unsubscribeFromTrip(User user, Long tripId) {
        // Check if trip exists
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        
        // Find the subscription if it exists
        UserTripSubscription subscription = subscriptionRepository.findByUserAndTrip(user, trip)
                .orElseThrow(() -> new RuntimeException("Not subscribed to this trip"));
        
        // Set status to CANCELLED instead of deleting
        subscription.setStatus(UserTripSubscription.SubscriptionStatus.CANCELLED);
        return subscriptionRepository.save(subscription);
    }

    @Override
    public boolean isTripSubscribed(User user, Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        
        return subscriptionRepository.findByUserAndTrip(user, trip)
                .map(sub -> sub.getStatus() == UserTripSubscription.SubscriptionStatus.ACTIVE)
                .orElse(false);
    }

    /**
     * Выдача прав администратора текущему пользователю
     * <p>
     * Нужен для демонстрации
     */
    @Deprecated
    public void getOwner() {
        var userDto = getCurrentUser();
        var user = repository.findByEmail(userDto.getEmail()).orElseThrow();
        user.setRole(Role.ADMIN);
        save(user);
    }
}