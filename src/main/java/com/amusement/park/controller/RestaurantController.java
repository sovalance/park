package com.amusement.park.controller;

import com.amusement.park.model.Restaurant;
import com.amusement.park.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Рестораны", description = "API для работы с ресторанами")
@CrossOrigin(origins = "*")
public class RestaurantController {

    @Autowired
    private final RestaurantService restaurantService;

    @GetMapping
    @Operation(summary = "Получить все открытые рестораны")
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить ресторан по ID")
    public ResponseEntity<Restaurant> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @GetMapping("/cuisine/{cuisineType}")
    @Operation(summary = "Получить рестораны по типу кухни")
    public ResponseEntity<List<Restaurant>> getRestaurantsByCuisine(@PathVariable String cuisineType) {
        return ResponseEntity.ok(restaurantService.getRestaurantsByCuisine(cuisineType));
    }

    @GetMapping("/location/{location}")
    @Operation(summary = "Получить рестораны по локации")
    public ResponseEntity<List<Restaurant>> getRestaurantsByLocation(@PathVariable String location) {
        return ResponseEntity.ok(restaurantService.getRestaurantsByLocation(location));
    }

    @GetMapping("/affordable/{maxPrice}")
    @Operation(summary = "Получить доступные рестораны")
    public ResponseEntity<List<Restaurant>> getAffordableRestaurants(@PathVariable Double maxPrice) {
        return ResponseEntity.ok(restaurantService.getAffordableRestaurants(maxPrice));
    }

    @GetMapping("/top-rated")
    @Operation(summary = "Получить топ ресторанов")
    public ResponseEntity<List<Restaurant>> getTopRatedRestaurants() {
        return ResponseEntity.ok(restaurantService.getTopRatedRestaurants());
    }

    @GetMapping("/open-now")
    @Operation(summary = "Получить рестораны, открытые сейчас")
    public ResponseEntity<List<Restaurant>> getOpenNowRestaurants() {
        return ResponseEntity.ok(restaurantService.getOpenNowRestaurants());
    }
}