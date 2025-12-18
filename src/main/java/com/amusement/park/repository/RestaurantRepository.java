package com.amusement.park.repository;

import com.amusement.park.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByIsOpenTrue();
    List<Restaurant> findByCuisineType(String cuisineType);
    List<Restaurant> findByLocation(String location);
    List<Restaurant> findByIsOpenTrueAndAveragePriceLessThanEqual(Double maxPrice);
    List<Restaurant> findByIsOpenTrueOrderByRatingDesc();
}