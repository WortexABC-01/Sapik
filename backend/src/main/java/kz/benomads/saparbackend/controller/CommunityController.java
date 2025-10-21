package kz.benomads.saparbackend.controller;

import kz.benomads.saparbackend.dto.CommunityDTO;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/communities")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService communityService;

    @GetMapping
    public ResponseEntity<List<CommunityDTO>> getAllCommunities() {
        return ResponseEntity.ok(communityService.getAllCommunities());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommunityDTO> getCommunityById(@PathVariable Long id) {
        return ResponseEntity.ok(communityService.getCommunityById(id));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<CommunityDTO>> getCommunityByCategory(@PathVariable String category) {
        return ResponseEntity.ok(communityService.getCommunityByCategory(category));
    }

    @PostMapping
    public ResponseEntity<CommunityDTO> createCommunity(@RequestBody CommunityDTO communityDTO) {
        User user = getCurrentUser();
        return new ResponseEntity<>(communityService.createCommunity(communityDTO, user.getId()), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommunityDTO> updateCommunity(@PathVariable Long id, @RequestBody CommunityDTO communityDTO) {
        return ResponseEntity.ok(communityService.updateCommunity(id, communityDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCommunity(@PathVariable Long id) {
        communityService.deleteCommunity(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<CommunityDTO> joinCommunity(@PathVariable Long id) {
        User user = getCurrentUser();
        return ResponseEntity.ok(communityService.joinCommunity(id, user.getId()));
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<CommunityDTO> leaveCommunity(@PathVariable Long id) {
        User user = getCurrentUser();
        return ResponseEntity.ok(communityService.leaveCommunity(id, user.getId()));
    }

    @GetMapping("/created")
    public ResponseEntity<List<CommunityDTO>> getCommunitiesCreatedByUser() {
        User user = getCurrentUser();
        return ResponseEntity.ok(communityService.getCommunitiesCreatedByUser(user.getId()));
    }

    @GetMapping("/joined")
    public ResponseEntity<List<CommunityDTO>> getCommunitiesJoinedByUser() {
        User user = getCurrentUser();
        return ResponseEntity.ok(communityService.getCommunitiesJoinedByUser(user.getId()));
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        return (User) authentication.getPrincipal();
    }

    // Exception handler for common errors
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
} 