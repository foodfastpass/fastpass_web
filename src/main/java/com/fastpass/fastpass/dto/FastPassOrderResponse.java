package com.fastpass.fastpass.dto;

import com.fastpass.fastpass.entity.FastPassOrder;
import com.fastpass.fastpass.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class FastPassOrderResponse {

    private Long orderId;
    private Long restaurantId;
    private String restaurantName;
    private Long productId;
    private String productName;
    private Integer amount;
    private PaymentStatus paymentStatus;
    private Long queueId;
    private LocalDateTime orderedAt;
    private LocalDateTime paidAt;
    private LocalDateTime cancelledAt;

    public static FastPassOrderResponse from(FastPassOrder order) {
        return FastPassOrderResponse.builder()
                .orderId(order.getId())
                .restaurantId(order.getRestaurant().getId())
                .restaurantName(order.getRestaurant().getName())
                .productId(order.getProduct().getId())
                .productName(order.getProduct().getName())
                .amount(order.getAmount())
                .paymentStatus(order.getPaymentStatus())
                .queueId(order.getQueueEntry() == null ? null : order.getQueueEntry().getId())
                .orderedAt(order.getOrderedAt())
                .paidAt(order.getPaidAt())
                .cancelledAt(order.getCancelledAt())
                .build();
    }
}
