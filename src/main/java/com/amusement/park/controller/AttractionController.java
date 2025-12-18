package com.amusement.park.controller;

import com.amusement.park.model.Attraction;
import com.amusement.park.model.AttractionType;
import com.amusement.park.service.AttractionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attractions")
@RequiredArgsConstructor
@Tag(name = "Аттракционы", description = "API для работы с аттракционами")
@CrossOrigin(origins = "*")
public class AttractionController {

    @Autowired
    private final AttractionService attractionService;

    @GetMapping
    @Operation(summary = "Получить все активные аттракционы")
    public ResponseEntity<List<Attraction>> getAllAttractions() {
        return ResponseEntity.ok(attractionService.getAllAttractions());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить аттракцион по ID")
    public ResponseEntity<Attraction> getAttractionById(@PathVariable Long id) {
        return ResponseEntity.ok(attractionService.getAttractionById(id));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Получить аттракционы по типу")
    public ResponseEntity<List<Attraction>> getAttractionsByType(@PathVariable AttractionType type) {
        return ResponseEntity.ok(attractionService.getAttractionsByType(type));
    }

    @GetMapping("/location/{location}")
    @Operation(summary = "Получить аттракционы по локации")
    public ResponseEntity<List<Attraction>> getAttractionsByLocation(@PathVariable String location) {
        return ResponseEntity.ok(attractionService.getAttractionsByLocation(location));
    }

    @GetMapping("/popular")
    @Operation(summary = "Получить популярные аттракционы")
    public ResponseEntity<List<Attraction>> getPopularAttractions() {
        return ResponseEntity.ok(attractionService.getPopularAttractions());
    }

    @GetMapping("/open-now")
    @Operation(summary = "Получить аттракционы, открытые сейчас")
    public ResponseEntity<List<Attraction>> getOpenNowAttractions() {
        return ResponseEntity.ok(attractionService.getOpenNowAttractions());
    }

    @GetMapping("/low-wait/{maxWaitTime}")
    @Operation(summary = "Получить аттракционы с малым временем ожидания")
    public ResponseEntity<List<Attraction>> getAttractionsWithLowWaitTime(@PathVariable Integer maxWaitTime) {
        return ResponseEntity.ok(attractionService.getAttractionsWithLowWaitTime(maxWaitTime));
    }

    @GetMapping("/zones")
    @Operation(summary = "Получить аттракционы по зонам")
    public ResponseEntity<Map<String, List<Attraction>>> getAttractionsByZone() {
        return ResponseEntity.ok(attractionService.getAttractionsByZone());
    }

    @GetMapping("/locations")
    @Operation(summary = "Получить все локации")
    public ResponseEntity<List<String>> getAllLocations() {
        return ResponseEntity.ok(attractionService.getAllLocations());
    }

    @PostMapping
    @Operation(summary = "Создать новый аттракцион")
    public ResponseEntity<Attraction> createAttraction(@RequestBody Attraction attraction) {
        return ResponseEntity.ok(attractionService.saveAttraction(attraction));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить аттракцион")
    public ResponseEntity<Void> deleteAttraction(@PathVariable Long id) {
        attractionService.deleteAttraction(id);
        return ResponseEntity.ok().build();
    }
}