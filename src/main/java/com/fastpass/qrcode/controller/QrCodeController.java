package com.fastpass.qrcode.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.qrcode.dto.QrResponse;
import com.fastpass.qrcode.service.QrCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class QrCodeController {

    private final QrCodeService qrCodeService;

    @GetMapping("/api/queue/{queueId}/qr")
    public CommonResponse<QrResponse> getMyQr(@PathVariable Long queueId) {
        return CommonResponse.success("QR code retrieved.", qrCodeService.getMyQr(queueId));
    }
}
