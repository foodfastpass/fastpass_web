package com.fastpass.qrcode.dto;

import com.fastpass.qrcode.entity.EntryQrCode;
import com.fastpass.qrcode.enums.QrStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class QrResponse {

    private Long queueId;
    private String qrToken;
    private QrStatus status;
    private LocalDateTime expiredAt;
    private LocalDateTime createdAt;

    public static QrResponse from(EntryQrCode qrCode) {
        return QrResponse.builder()
                .queueId(qrCode.getQueueEntry().getId())
                .qrToken(qrCode.getQrToken())
                .status(qrCode.getStatus())
                .expiredAt(qrCode.getExpiredAt())
                .createdAt(qrCode.getCreatedAt())
                .build();
    }
}
