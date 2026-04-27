package com.fastpass.queue.dto;

import com.fastpass.queue.entity.QueueEntry;
import com.fastpass.queue.enums.QueueStatus;
import com.fastpass.queue.enums.QueueType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class QueueResponse {

    private Long queueId;
    private Long restaurantId;
    private String restaurantName;
    private Long userId;
    private String userName;
    private Integer partySize;
    private QueueType queueType;
    private QueueStatus status;
    private Integer queueNumber;
    private Integer estimatedWaitMinutes;
    private LocalDateTime createdAt;

    public static QueueResponse from(QueueEntry queueEntry) {
        return QueueResponse.builder()
                .queueId(queueEntry.getId())
                .restaurantId(queueEntry.getRestaurant().getId())
                .restaurantName(queueEntry.getRestaurant().getName())
                .userId(queueEntry.getUser().getId())
                .userName(queueEntry.getUser().getName())
                .partySize(queueEntry.getPartySize())
                .queueType(queueEntry.getQueueType())
                .status(queueEntry.getStatus())
                .queueNumber(queueEntry.getQueueNumber())
                .estimatedWaitMinutes(queueEntry.getEstimatedWaitMinutes())
                .createdAt(queueEntry.getCreatedAt())
                .build();
    }
}
