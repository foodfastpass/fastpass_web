package com.fastpass.restaurant.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.restaurant.dto.RestaurantResponse;
import com.fastpass.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/restaurants")
public class AdminRestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping("/pending")
    public CommonResponse<List<RestaurantResponse>> getPendingRestaurants() {
        return CommonResponse.success("Pending restaurants retrieved.", restaurantService.getPendingRestaurants());
    }

    @PatchMapping("/{restaurantId}/approve")
    public CommonResponse<RestaurantResponse> approveRestaurant(@PathVariable Long restaurantId) {
        return CommonResponse.success("Restaurant approved.", restaurantService.approveRestaurant(restaurantId));
    }

    @PatchMapping("/{restaurantId}/reject")
    public CommonResponse<RestaurantResponse> rejectRestaurant(@PathVariable Long restaurantId) {
        return CommonResponse.success("Restaurant rejected.", restaurantService.rejectRestaurant(restaurantId));
    }
}
