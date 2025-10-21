package kz.benomads.saparbackend.mapper;

import kz.benomads.saparbackend.dto.UserDto;
import kz.benomads.saparbackend.entity.User;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class UserDtoMapper implements Function<User, UserDto> {

    @Override
    public UserDto apply(User user) {
        return UserDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .profileImage(user.getProfilePhotoUrl())
                .bio(user.getBio())
                .role(user.getRole())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
