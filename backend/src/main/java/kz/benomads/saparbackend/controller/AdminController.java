package kz.benomads.saparbackend.controller;

import kz.benomads.saparbackend.dto.BookingDto;
import kz.benomads.saparbackend.dto.DashboardStatsDto;
import kz.benomads.saparbackend.dto.UserDto;
import kz.benomads.saparbackend.entity.Role;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.repository.UserRepository;
import kz.benomads.saparbackend.service.BookingService;
import kz.benomads.saparbackend.service.TripService;
import kz.benomads.saparbackend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final TripService tripService;
    private final BookingService bookingService;
    private final UserRepository userRepository;

    public AdminController(UserService userService,
                           TripService tripService,
                           BookingService bookingService,
                           UserRepository userRepository) {
        this.userService = userService;
        this.tripService = tripService;
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    // Get all users (admin only)
    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserDto> userDtos = users.stream()
                .map(user -> new UserDto(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole(),
                        user.getCreatedAt()))
                .toList();
        return ResponseEntity.ok(userDtos);
    }
    
    // Get user by id (admin only)
    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        UserDto userDto = new UserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
        
        return ResponseEntity.ok(userDto);
    }
    
    // Update user (admin only)
    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        if (userDto.getFullName() != null) {
            user.setFullName(userDto.getFullName());
        }
        
        if (userDto.getEmail() != null) {
            user.setEmail(userDto.getEmail());
        }
        
        if (userDto.getRole() != null) {
            user.setRole(Role.valueOf(String.valueOf(userDto.getRole())));
        }
        
        User updatedUser = userRepository.save(user);
        
        UserDto updatedUserDto = new UserDto(
                updatedUser.getId(),
                updatedUser.getFullName(),
                updatedUser.getEmail(),
                updatedUser.getRole(),
                updatedUser.getCreatedAt());
        
        return ResponseEntity.ok(updatedUserDto);
    }
    
    // Delete user (admin only)
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        // Check if the user is the last admin
        if (user.getRole() == Role.ADMIN) {
            long adminCount = userRepository.countByRole(Role.ADMIN);
            if (adminCount <= 1) {
                return ResponseEntity.badRequest().body(Map.of("message", "Cannot delete the last admin user"));
            }
        }
        
        userRepository.delete(user);
        
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }
    
    // Get all bookings (admin only)
    @GetMapping("/bookings")
    public ResponseEntity<List<BookingDto>> getAllBookings() {
        List<BookingDto> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }
    
    // Update booking status (admin only)
    @PutMapping("/bookings/{id}/status")
    public ResponseEntity<BookingDto> updateBookingStatus(
            @PathVariable Long id, 
            @RequestBody Map<String, String> statusData) {
        
        String status = statusData.get("status");
        if (status == null) {
            throw new RuntimeException("Status is required");
        }
        
        BookingDto updatedBooking = bookingService.updateBookingStatus(id, status);
        return ResponseEntity.ok(updatedBooking);
    }
    
    // Get dashboard statistics (admin only)
    @GetMapping("/dashboard/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        long userCount = userRepository.count();
        long tripCount = tripService.getTripCount();
        
        // Get booking stats
        long bookingCount = bookingService.getBookingCount();
        double totalRevenue = bookingService.getTotalRevenue();
        List<BookingDto> recentBookings = bookingService.getRecentBookings(5);
        
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalUsers(userCount);
        stats.setTotalTrips(tripCount);
        stats.setTotalBookings(bookingCount);
        stats.setTotalRevenue(totalRevenue);
        stats.setRecentBookings(recentBookings);
        
        return ResponseEntity.ok(stats);
    }
} 