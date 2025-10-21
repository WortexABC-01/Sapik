package kz.benomads.saparbackend.service;

import kz.benomads.saparbackend.dto.CommunityDTO;

import java.util.List;

public interface CommunityService {
    
    List<CommunityDTO> getAllCommunities();
    
    CommunityDTO getCommunityById(Long id);
    
    List<CommunityDTO> getCommunityByCategory(String category);
    
    CommunityDTO createCommunity(CommunityDTO communityDTO, Long userId);
    
    CommunityDTO updateCommunity(Long id, CommunityDTO communityDTO);
    
    void deleteCommunity(Long id);
    
    CommunityDTO joinCommunity(Long communityId, Long userId);
    
    CommunityDTO leaveCommunity(Long communityId, Long userId);
    
    List<CommunityDTO> getCommunitiesCreatedByUser(Long userId);
    
    List<CommunityDTO> getCommunitiesJoinedByUser(Long userId);
} 