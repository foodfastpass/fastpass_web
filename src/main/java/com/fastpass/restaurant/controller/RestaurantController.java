package com.fastpass.restaurant.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.restaurant.dto.RestaurantCreateRequest;
import com.fastpass.restaurant.dto.RestaurantResponse;
import com.fastpass.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping
    public CommonResponse<List<RestaurantResponse>> getRestaurants() {
        return CommonResponse.success("Approved restaurants retrieved.", restaurantService.getApprovedRestaurants());
    }

    @GetMapping("/{restaurantId}")
    public CommonResponse<RestaurantResponse> getRestaurant(@PathVariable Long restaurantId) {
        return CommonResponse.success("Restaurant retrieved.", restaurantService.getApprovedRestaurant(restaurantId));
    }

    @PostMapping
    public CommonResponse<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantCreateRequest request) {
        return CommonResponse.success("Restaurant registration requested.", restaurantService.createRestaurant(request));
    }
}
