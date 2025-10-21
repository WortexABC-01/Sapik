package kz.benomads.saparbackend.mapper;

import kz.benomads.saparbackend.dto.CommunityDTO;
import kz.benomads.saparbackend.dto.CommunityEventDTO;
import kz.benomads.saparbackend.entity.Community;
import kz.benomads.saparbackend.entity.CommunityEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Mapper(componentModel = "spring")
public interface CommunityMapper {
    
    @Mapping(source = "createdBy.id", target = "createdById")
    @Mapping(source = "createdBy.username", target = "createdByUsername")
    CommunityDTO toDTO(Community community);
    
    List<CommunityDTO> toDTOList(List<Community> communities);
    
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "membersList", ignore = true)
    Community toEntity(CommunityDTO communityDTO);
    
    @Mapping(source = "date", target = "date", qualifiedByName = "stringToLocalDate")
    CommunityEvent toEventEntity(CommunityEventDTO eventDTO);
    
    @Mapping(source = "date", target = "date", qualifiedByName = "localDateToString")
    CommunityEventDTO toEventDTO(CommunityEvent event);
    
    @Named("stringToLocalDate")
    default LocalDate stringToLocalDate(String date) {
        if (date == null) return null;
        return LocalDate.parse(date, DateTimeFormatter.ISO_DATE);
    }
    
    @Named("localDateToString")
    default String localDateToString(LocalDate date) {
        if (date == null) return null;
        return date.format(DateTimeFormatter.ISO_DATE);
    }
} 