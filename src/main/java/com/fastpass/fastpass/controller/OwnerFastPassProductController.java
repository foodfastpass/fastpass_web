package com.fastpass.fastpass.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.fastpass.dto.FastPassProductCreateRequest;
import com.fastpass.fastpass.dto.FastPassProductResponse;
import com.fastpass.fastpass.dto.FastPassProductUpdateRequest;
import com.fastpass.fastpass.service.FastPassProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/owner")
public class OwnerFastPassProductController {

    private final FastPassProductService fastPassProductService;

    @PostMapping("/restaurants/{restaurantId}/fast-pass/products")
    public CommonResponse<FastPassProductResponse> createProduct(
            @PathVariable Long restaurantId,
            @Valid @RequestBody FastPassProductCreateRequest request
    ) {
        return CommonResponse.success(
                "FastPass product created.",
                fastPassProductService.createProduct(restaurantId, request)
        );
    }

    @PutMapping("/fast-pass/products/{productId}")
    public CommonResponse<FastPassProductResponse> updateProduct(
            @PathVariable Long productId,
            @RequestBody FastPassProductUpdateRequest request
    ) {
        return CommonResponse.success(
                "FastPass product updated.",
                fastPassProductService.updateProduct(productId, request)
        );
    }
}
