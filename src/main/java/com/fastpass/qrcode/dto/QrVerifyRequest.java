package com.fastpass.qrcode.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class QrVerifyRequest {

    @NotBlank
    private String qrToken;
}
