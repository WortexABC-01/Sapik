package kz.benomads.saparbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommunityDTO {
    private Long id;
    private String name;
    private String description;
    private int members;
    private String image;
    private String category;
    private String location;
    private int foundedYear;
    private Map<String, String> socialMedia = new HashMap<>();
    private List<CommunityEventDTO> events = new ArrayList<>();
    private Long createdById;
    private String createdByUsername;
} 