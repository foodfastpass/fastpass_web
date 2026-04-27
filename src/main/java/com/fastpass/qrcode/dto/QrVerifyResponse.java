package com.fastpass.qrcode.dto;

import com.fastpass.queue.entity.QueueEntry;
import com.fastpass.queue.enums.QueueStatus;
import com.fastpass.queue.enums.QueueType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class QrVerifyResponse {

    private boolean valid;
    private Long queueId;
    private Long restaurantId;
    private String restaurantName;
    private String userName;
    private Integer partySize;
    private QueueType queueType;
    private QueueStatus queueStatus;
    private String message;

    public static QrVerifyResponse valid(QueueEntry queueEntry, String message) {
        return from(queueEntry, true, message);
    }

    public static QrVerifyResponse invalid(String message) {
        return QrVerifyResponse.builder()
                .valid(false)
                .message(message)
                .build();
    }

    public static QrVerifyResponse invalid(QueueEntry queueEntry, String message) {
        return from(queueEntry, false, message);
    }

    private static QrVerifyResponse from(QueueEntry queueEntry, boolean valid, String message) {
        return QrVerifyResponse.builder()
                .valid(valid)
                .queueId(queueEntry.getId())
                .restaurantId(queueEntry.getRestaurant().getId())
                .restaurantName(queueEntry.getRestaurant().getName())
                .userName(queueEntry.getUser().getName())
                .partySize(queueEntry.getPartySize())
                .queueType(queueEntry.getQueueType())
                .queueStatus(queueEntry.getStatus())
                .message(message)
                .build();
    }
}
