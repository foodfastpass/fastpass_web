package com.fastpass.qrcode.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.qrcode.dto.QrVerifyRequest;
import com.fastpass.qrcode.dto.QrVerifyResponse;
import com.fastpass.qrcode.service.QrCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/owner/qr")
public class OwnerQrCodeController {

    private final QrCodeService qrCodeService;

    @PostMapping("/verify")
    public CommonResponse<QrVerifyResponse> verifyQr(@Valid @RequestBody QrVerifyRequest request) {
        return CommonResponse.success("QR code verified.", qrCodeService.verifyQr(request));
    }

    @PostMapping("/use")
    public CommonResponse<QrVerifyResponse> useQr(@Valid @RequestBody QrVerifyRequest request) {
        return CommonResponse.success("QR code use processed.", qrCodeService.useQr(request));
    }
}
