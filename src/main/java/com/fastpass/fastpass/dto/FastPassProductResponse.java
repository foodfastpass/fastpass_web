package com.fastpass.fastpass.dto;

import com.fastpass.fastpass.entity.FastPassProduct;
import com.fastpass.fastpass.enums.FastPassProductStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Builder
public class FastPassProductResponse {

    private Long id;
    private Long restaurantId;
    private String restaurantName;
    private String name;
    private Integer price;
    private Integer maxDailyCount;
    private Integer availableCount;
    private LocalTime startTime;
    private LocalTime endTime;
    private FastPassProductStatus status;
    private LocalDateTime createdAt;

    public static FastPassProductResponse from(FastPassProduct product) {
        return FastPassProductResponse.builder()
                .id(product.getId())
                .restaurantId(product.getRestaurant().getId())
                .restaurantName(product.getRestaurant().getName())
                .name(product.getName())
                .price(product.getPrice())
                .maxDailyCount(product.getMaxDailyCount())
                .availableCount(product.getAvailableCount())
                .startTime(product.getStartTime())
                .endTime(product.getEndTime())
                .status(product.getStatus())
                .createdAt(product.getCreatedAt())
                .build();
    }
}
