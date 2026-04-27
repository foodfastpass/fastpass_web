package com.fastpass.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Getter
@NoArgsConstructor
public class RestaurantCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    private String phone;
    private String description;
    private LocalTime openTime;
    private LocalTime closeTime;
}
