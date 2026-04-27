package com.fastpass.fastpass.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.fastpass.dto.FastPassProductResponse;
import com.fastpass.fastpass.service.FastPassProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/restaurants/{restaurantId}/fast-pass/products")
public class FastPassProductController {

    private final FastPassProductService fastPassProductService;

    @GetMapping
    public CommonResponse<List<FastPassProductResponse>> getActiveProducts(@PathVariable Long restaurantId) {
        return CommonResponse.success(
                "FastPass products retrieved.",
                fastPassProductService.getActiveProducts(restaurantId)
        );
    }
}
