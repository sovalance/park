package com.amusement.park.repository;

import com.amusement.park.model.Attraction;
import com.amusement.park.model.AttractionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttractionRepository extends JpaRepository<Attraction, Long> {
    List<Attraction> findByIsActiveTrue();
    List<Attraction> findByType(AttractionType type);
    List<Attraction> findByLocation(String location);
    List<Attraction> findByIsActiveTrueAndCurrentWaitTimeLessThanEqual(Integer maxWaitTime);
    List<Attraction> findByIsActiveTrueOrderByPopularityDesc();
}