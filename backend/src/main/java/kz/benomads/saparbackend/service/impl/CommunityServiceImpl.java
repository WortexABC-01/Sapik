package kz.benomads.saparbackend.service.impl;

import kz.benomads.saparbackend.dto.CommunityDTO;
import kz.benomads.saparbackend.entity.Community;
import kz.benomads.saparbackend.entity.User;
import kz.benomads.saparbackend.mapper.CommunityMapper;
import kz.benomads.saparbackend.repository.CommunityRepository;
import kz.benomads.saparbackend.repository.UserRepository;
import kz.benomads.saparbackend.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommunityServiceImpl implements CommunityService {

    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;
    private final CommunityMapper communityMapper;

    public CommunityServiceImpl(CommunityRepository communityRepository,
                                UserRepository userRepository,
                                CommunityMapper communityMapper) {
        this.communityRepository = communityRepository;
        this.userRepository = userRepository;
        this.communityMapper = communityMapper;
    }


    @Override
    public List<CommunityDTO> getAllCommunities() {
        return communityMapper.toDTOList(communityRepository.findAll());
    }

    @Override
    public CommunityDTO getCommunityById(Long id) {
        Community community = communityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Community not found with id " + id));
        return communityMapper.toDTO(community);
    }

    @Override
    public List<CommunityDTO> getCommunityByCategory(String category) {
        return communityMapper.toDTOList(communityRepository.findByCategory(category));
    }

    @Override
    @Transactional
    public CommunityDTO createCommunity(CommunityDTO communityDTO, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id " + userId));
        
        Community community = communityMapper.toEntity(communityDTO);
        community.setCreatedBy(user);
        community.getMembersList().add(user); // Creator is automatically a member
        community.setMembers(1); // Set initial member count
        
        Community savedCommunity = communityRepository.save(community);
        return communityMapper.toDTO(savedCommunity);
    }

    @Override
    @Transactional
    public CommunityDTO updateCommunity(Long id, CommunityDTO communityDTO) {
        Community existingCommunity = communityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Community not found with id " + id));
        
        // Update fields
        existingCommunity.setName(communityDTO.getName());
        existingCommunity.setDescription(communityDTO.getDescription());
        existingCommunity.setImage(communityDTO.getImage());
        existingCommunity.setCategory(communityDTO.getCategory());
        existingCommunity.setLocation(communityDTO.getLocation());
        existingCommunity.setFoundedYear(communityDTO.getFoundedYear());
        existingCommunity.setSocialMedia(communityDTO.getSocialMedia());
        
        Community updatedCommunity = communityRepository.save(existingCommunity);
        return communityMapper.toDTO(updatedCommunity);
    }

    @Override
    @Transactional
    public void deleteCommunity(Long id) {
        if (!communityRepository.existsById(id)) {
            throw new RuntimeException("Community not found with id " + id);
        }
        communityRepository.deleteById(id);
    }

    @Override
    @Transactional
    public CommunityDTO joinCommunity(Long communityId, Long userId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new RuntimeException("Community not found with id " + communityId));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id " + userId));
        
        // Check if user is already a member
        if (community.getMembersList().stream().anyMatch(member -> member.getId().equals(userId))) {
            throw new RuntimeException("User is already a member of this community");
        }
        
        community.getMembersList().add(user);
        community.setMembers(community.getMembersList().size());
        Community updatedCommunity = communityRepository.save(community);
        
        return communityMapper.toDTO(updatedCommunity);
    }

    @Override
    @Transactional
    public CommunityDTO leaveCommunity(Long communityId, Long userId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new RuntimeException("Community not found with id " + communityId));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id " + userId));
        
        // Check if user is a member
        if (community.getMembersList().stream().noneMatch(member -> member.getId().equals(userId))) {
            throw new RuntimeException("User is not a member of this community");
        }
        
        // Check if user is the creator
        if (community.getCreatedBy().getId().equals(userId)) {
            throw new RuntimeException("Creator cannot leave the community");
        }
        
        community.getMembersList().removeIf(member -> member.getId().equals(userId));
        community.setMembers(community.getMembersList().size());
        Community updatedCommunity = communityRepository.save(community);
        
        return communityMapper.toDTO(updatedCommunity);
    }

    @Override
    public List<CommunityDTO> getCommunitiesCreatedByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id " + userId));
        
        return communityMapper.toDTOList(communityRepository.findCommunitiesCreatedByUser(user));
    }

    @Override
    public List<CommunityDTO> getCommunitiesJoinedByUser(Long userId) {
        return communityMapper.toDTOList(communityRepository.findCommunitiesJoinedByUser(userId));
    }
} 