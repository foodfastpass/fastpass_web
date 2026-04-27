package com.fastpass.fastpass.dto;

import com.fastpass.fastpass.enums.FastPassProductStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Getter
@NoArgsConstructor
public class FastPassProductUpdateRequest {

    private String name;
    private Integer price;
    private Integer maxDailyCount;
    private Integer availableCount;
    private LocalTime startTime;
    private LocalTime endTime;
    private FastPassProductStatus status;
}
