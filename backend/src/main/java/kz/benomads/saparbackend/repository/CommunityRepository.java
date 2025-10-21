package kz.benomads.saparbackend.repository;

import kz.benomads.saparbackend.entity.Community;
import kz.benomads.saparbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommunityRepository extends JpaRepository<Community, Long> {
    
    List<Community> findByCategory(String category);
    
    Optional<Community> findByIdAndMembersListContaining(Long id, User user);
    
    @Query("SELECT c FROM Community c WHERE c.createdBy = ?1")
    List<Community> findCommunitiesCreatedByUser(User user);
    
    @Query("SELECT c FROM Community c JOIN c.membersList m WHERE m.id = ?1")
    List<Community> findCommunitiesJoinedByUser(Long userId);
} 