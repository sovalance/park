package com.amusement.park.service;

import com.amusement.park.model.Attraction;
import com.amusement.park.model.AttractionType;
import com.amusement.park.repository.AttractionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttractionService {

    @Autowired
    private final AttractionRepository attractionRepository;

    public List<Attraction> getAllAttractions() {
        return attractionRepository.findByIsActiveTrue();
    }

    public Attraction getAttractionById(Long id) {
        return attractionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Аттракцион не найден"));
    }

    public List<Attraction> getAttractionsByType(AttractionType type) {
        return attractionRepository.findByType(type);
    }

    public List<Attraction> getAttractionsByLocation(String location) {
        return attractionRepository.findByLocation(location);
    }

    public List<Attraction> getAttractionsWithLowWaitTime(Integer maxWaitTime) {
        return attractionRepository.findByIsActiveTrueAndCurrentWaitTimeLessThanEqual(maxWaitTime);
    }

    public List<Attraction> getPopularAttractions() {
        return attractionRepository.findByIsActiveTrueOrderByPopularityDesc();
    }

    public List<Attraction> getOpenNowAttractions() {
        LocalTime now = LocalTime.now();
        return attractionRepository.findByIsActiveTrue().stream()
                .filter(attraction -> attraction.isOpenNow())
                .collect(Collectors.toList());
    }

    public Map<String, List<Attraction>> getAttractionsByZone() {
        return attractionRepository.findByIsActiveTrue().stream()
                .collect(Collectors.groupingBy(Attraction::getLocation));
    }

    public List<String> getAllLocations() {
        return attractionRepository.findByIsActiveTrue().stream()
                .map(Attraction::getLocation)
                .distinct()
                .collect(Collectors.toList());
    }

    public Attraction saveAttraction(Attraction attraction) {
        if (attraction.getIsActive() == null) {
            attraction.setIsActive(true);
        }
        return attractionRepository.save(attraction);
    }

    public void deleteAttraction(Long id) {
        Attraction attraction = getAttractionById(id);
        attraction.setIsActive(false);
        attractionRepository.save(attraction);
    }
}