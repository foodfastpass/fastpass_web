package com.fastpass.fastpass.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Getter
@NoArgsConstructor
public class FastPassProductCreateRequest {

    @NotBlank
    private String name;

    @NotNull
    @Min(0)
    private Integer price;

    @NotNull
    @Min(1)
    private Integer maxDailyCount;

    @NotNull
    @Min(0)
    private Integer availableCount;

    private LocalTime startTime;
    private LocalTime endTime;
}
