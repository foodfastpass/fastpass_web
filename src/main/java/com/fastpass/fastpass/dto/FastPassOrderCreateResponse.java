package com.fastpass.fastpass.dto;

import com.fastpass.fastpass.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FastPassOrderCreateResponse {

    private Long orderId;
    private Integer amount;
    private PaymentStatus paymentStatus;
    private String paymentUrl;

    public static FastPassOrderCreateResponse of(
            Long orderId,
            Integer amount,
            PaymentStatus paymentStatus,
            String paymentUrl
    ) {
        return FastPassOrderCreateResponse.builder()
                .orderId(orderId)
                .amount(amount)
                .paymentStatus(paymentStatus)
                .paymentUrl(paymentUrl)
                .build();
    }
}
