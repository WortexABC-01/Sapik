package kz.benomads.saparbackend.mapper;

import kz.benomads.saparbackend.dto.TripDto;
import kz.benomads.saparbackend.dto.UserDto;
import kz.benomads.saparbackend.entity.Trip;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TripMapper {

    @Autowired
    private UserService userService;

    public TripDto mapToDto(Trip trip) {
        return mapToDto(trip, null);
    }

    public TripDto mapToDto(Trip trip, User user) {
        TripDto.TripDtoBuilder builder = TripDto.builder()
                .id(trip.getId())
                .title(trip.getTitle())
                .description(trip.getDescription())
                .location(trip.getLocation())
                .duration(trip.getDuration())
                .difficulty(trip.getDifficulty())
                .price(trip.getPrice())
                .image(trip.getImage())
                .averageRating(trip.getAverageRating())
                .isFavorite(trip.getIsFavorite() != null ? trip.getIsFavorite() : false)
                .isSubscribed(false)
                .reviewCount(trip.getReviews() != null ? trip.getReviews().size() : 0)
                .capacity(trip.getCapacity())
                .requiredItems(trip.getRequiredItems())
                .additionalInfo(trip.getAdditionalInfo())
                .additionalImages(trip.getAdditionalImages())
                .tripLeader(trip.getTripLeader());

        if (user != null) {
            try {
                boolean isSubscribed = userService.isTripSubscribed(user, trip.getId());
                builder.isSubscribed(isSubscribed);
            } catch (Exception e) {
                // Ignore errors and default to not subscribed
            }
        }

        return builder.build();
    }
}