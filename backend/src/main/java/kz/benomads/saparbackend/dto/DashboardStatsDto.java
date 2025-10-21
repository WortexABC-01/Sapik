package kz.benomads.saparbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalUsers;
    private long totalTrips;
    private long totalBookings;
    private double totalRevenue;
    private List<BookingDto> recentBookings;
} 