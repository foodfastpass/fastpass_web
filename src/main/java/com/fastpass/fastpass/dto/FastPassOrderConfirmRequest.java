package com.fastpass.fastpass.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class FastPassOrderConfirmRequest {

    @NotBlank
    private String paymentKey;
}
