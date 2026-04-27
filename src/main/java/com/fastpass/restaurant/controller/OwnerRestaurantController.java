package com.fastpass.restaurant.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.restaurant.dto.RestaurantResponse;
import com.fastpass.restaurant.dto.RestaurantUpdateRequest;
import com.fastpass.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/owner/restaurants")
public class OwnerRestaurantController {

    private final RestaurantService restaurantService;

    @PutMapping("/{restaurantId}")
    public CommonResponse<RestaurantResponse> updateRestaurant(
            @PathVariable Long restaurantId,
            @RequestBody RestaurantUpdateRequest request
    ) {
        return CommonResponse.success("Restaurant updated.", restaurantService.updateRestaurant(restaurantId, request));
    }
}
