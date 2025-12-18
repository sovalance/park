package com.amusement.park.service;

import com.amusement.park.model.Restaurant;
import com.amusement.park.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    @Autowired
    private final RestaurantRepository restaurantRepository;

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findByIsOpenTrue();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ресторан не найден"));
    }

    public List<Restaurant> getRestaurantsByCuisine(String cuisineType) {
        return restaurantRepository.findByCuisineType(cuisineType);
    }

    public List<Restaurant> getRestaurantsByLocation(String location) {
        return restaurantRepository.findByLocation(location);
    }

    public List<Restaurant> getAffordableRestaurants(Double maxPrice) {
        return restaurantRepository.findByIsOpenTrueAndAveragePriceLessThanEqual(maxPrice);
    }

    public List<Restaurant> getTopRatedRestaurants() {
        return restaurantRepository.findByIsOpenTrueOrderByRatingDesc();
    }

    public List<Restaurant> getOpenNowRestaurants() {
        LocalTime now = LocalTime.now();
        return restaurantRepository.findByIsOpenTrue().stream()
                .filter(restaurant -> restaurant.isOpenNow())
                .collect(Collectors.toList());
    }
}