package com.fastpass.fastpass.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.fastpass.dto.FastPassOrderConfirmRequest;
import com.fastpass.fastpass.dto.FastPassOrderCreateRequest;
import com.fastpass.fastpass.dto.FastPassOrderCreateResponse;
import com.fastpass.fastpass.dto.FastPassOrderResponse;
import com.fastpass.fastpass.service.FastPassOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fast-pass/orders")
public class FastPassOrderController {

    private final FastPassOrderService fastPassOrderService;

    @PostMapping
    public CommonResponse<FastPassOrderCreateResponse> createOrder(
            @Valid @RequestBody FastPassOrderCreateRequest request
    ) {
        return CommonResponse.success("FastPass order created.", fastPassOrderService.createOrder(request));
    }

    @PostMapping("/{orderId}/confirm")
    public CommonResponse<FastPassOrderResponse> confirmOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody FastPassOrderConfirmRequest request
    ) {
        return CommonResponse.success("FastPass order confirmed.", fastPassOrderService.confirmOrder(orderId, request));
    }

    @GetMapping("/me")
    public CommonResponse<List<FastPassOrderResponse>> getMyOrders() {
        return CommonResponse.success("My FastPass orders retrieved.", fastPassOrderService.getMyOrders());
    }

    @PatchMapping("/{orderId}/cancel")
    public CommonResponse<FastPassOrderResponse> cancelOrder(@PathVariable Long orderId) {
        return CommonResponse.success("FastPass order cancelled.", fastPassOrderService.cancelOrder(orderId));
    }
}
