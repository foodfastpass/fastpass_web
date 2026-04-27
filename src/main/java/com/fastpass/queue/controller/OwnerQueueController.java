package com.fastpass.queue.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.queue.dto.OwnerQueueListResponse;
import com.fastpass.queue.dto.QueueResponse;
import com.fastpass.queue.service.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/owner")
public class OwnerQueueController {

    private final QueueService queueService;

    @GetMapping("/restaurants/{restaurantId}/queue")
    public CommonResponse<OwnerQueueListResponse> getOwnerQueue(@PathVariable Long restaurantId) {
        return CommonResponse.success("Restaurant queue retrieved.", queueService.getOwnerQueue(restaurantId));
    }

    @PatchMapping("/queue/{queueId}/call")
    public CommonResponse<QueueResponse> callQueue(@PathVariable Long queueId) {
        return CommonResponse.success("Queue called.", queueService.callQueue(queueId));
    }

    @PatchMapping("/queue/{queueId}/enter")
    public CommonResponse<QueueResponse> enterQueue(@PathVariable Long queueId) {
        return CommonResponse.success("Queue entered.", queueService.enterQueue(queueId));
    }

    @PatchMapping("/queue/{queueId}/no-show")
    public CommonResponse<QueueResponse> noShowQueue(@PathVariable Long queueId) {
        return CommonResponse.success("Queue marked as no-show.", queueService.noShowQueue(queueId));
    }
}
