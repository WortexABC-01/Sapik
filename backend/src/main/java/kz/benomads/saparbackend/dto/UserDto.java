package kz.benomads.saparbackend.dto;

import kz.benomads.saparbackend.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String email;
    private String fullName;
    private String profileImage;
    private String bio;
    private Role role;
    private LocalDateTime updatedAt;

    public UserDto(Long id,
                   String fullName,
                   String email) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
    }

    public UserDto(Long id,
                   String fullName,
                   String email,
                   String profilePhotoUrl) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.profileImage = profilePhotoUrl;
    }

    public UserDto(Long id,
                   String fullName,
                   String email,
                   Role role,
                   LocalDateTime updatedAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.updatedAt = updatedAt;
    }
}