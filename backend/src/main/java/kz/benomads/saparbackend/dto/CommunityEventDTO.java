package kz.benomads.saparbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommunityEventDTO {
    private Long id;
    private String title;
    private String date; // String format for easier frontend handling
    private int participants;
} 
 