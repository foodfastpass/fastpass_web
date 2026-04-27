package com.fastpass.fastpass.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class FastPassOrderCreateRequest {

    @NotNull
    private Long restaurantId;

    @NotNull
    private Long productId;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer partySize;
}
