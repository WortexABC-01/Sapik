package kz.benomads.saparbackend.service;

import kz.benomads.saparbackend.dto.UserDto;
import kz.benomads.saparbackend.dto.UserProfileUpdateRequest;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.entity.UserTripFavorite;
import kz.benomads.saparbackend.entity.UserTripSubscription;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface UserService {

    public User save(User user);
    public User create(User user);
    public UserDto getByFullName(String fullName);
    UserDto getProfile(User user);
    User updateProfile(User user, UserProfileUpdateRequest profileData);
    String uploadProfilePhoto(User user, MultipartFile photo);
    
    // Favorite trips methods
    List<Trip> getFavoriteTrips(User user);
    UserTripFavorite addFavoriteTrip(User user, Long tripId);
    void removeFavoriteTrip(User user, Long tripId);
    boolean isTripFavorite(User user, Long tripId);
    
    // Trip subscription methods
    List<Trip> getSubscribedTrips(User user);
    UserTripSubscription subscribeToTrip(User user, Long tripId);
    UserTripSubscription unsubscribeFromTrip(User user, Long tripId);
    boolean isTripSubscribed(User user, Long tripId);
}
