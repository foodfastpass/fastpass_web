package com.fastpass.queue.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class OwnerQueueListResponse {

    private Long restaurantId;
    private long waitingCount;
    private long fastPassCount;
    private long normalCount;
    private List<QueueResponse> entries;

    public static OwnerQueueListResponse of(
            Long restaurantId,
            long waitingCount,
            long fastPassCount,
            long normalCount,
            List<QueueResponse> entries
    ) {
        return OwnerQueueListResponse.builder()
                .restaurantId(restaurantId)
                .waitingCount(waitingCount)
                .fastPassCount(fastPassCount)
                .normalCount(normalCount)
                .entries(entries)
                .build();
    }
}
