package com.fastpass.queue.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class QueueJoinRequest {

    @NotNull
    @Min(1)
    @Max(10)
    private Integer partySize;
}
