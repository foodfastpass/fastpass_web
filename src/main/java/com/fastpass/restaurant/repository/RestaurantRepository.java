package com.fastpass.restaurant.repository;

import com.fastpass.restaurant.entity.Restaurant;
import com.fastpass.restaurant.enums.RestaurantStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByStatus(RestaurantStatus status);

    List<Restaurant> findByOwnerId(Long ownerId);

    Optional<Restaurant> findByIdAndOwnerId(Long restaurantId, Long ownerId);

    Optional<Restaurant> findByName(String name);
}
