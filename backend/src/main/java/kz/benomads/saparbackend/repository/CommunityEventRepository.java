package kz.benomads.saparbackend.repository;

import kz.benomads.saparbackend.entity.Community;
import kz.benomads.saparbackend.entity.CommunityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CommunityEventRepository extends JpaRepository<CommunityEvent, Long> {
    
    List<CommunityEvent> findByCommunity(Community community);
    
    List<CommunityEvent> findByCommunityAndDateGreaterThanEqual(Community community, LocalDate date);
    
    List<CommunityEvent> findByDateBetween(LocalDate startDate, LocalDate endDate);
} 