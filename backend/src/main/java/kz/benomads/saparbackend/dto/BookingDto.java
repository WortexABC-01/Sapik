package kz.benomads.saparbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingDto {
    private Long id;
    private Long userId;
    private String userName;
    private Long tripId;
    private String tripTitle;
    private String status;
    private Double amount;
    private LocalDateTime createdAt;
} 