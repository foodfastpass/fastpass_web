package com.fastpass.queue.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.queue.dto.QueueJoinRequest;
import com.fastpass.queue.dto.QueueResponse;
import com.fastpass.queue.service.QueueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    @PostMapping("/api/restaurants/{restaurantId}/queue")
    public CommonResponse<QueueResponse> joinNormalQueue(
            @PathVariable Long restaurantId,
            @Valid @RequestBody QueueJoinRequest request
    ) {
        return CommonResponse.success("Queue joined.", queueService.joinNormalQueue(restaurantId, request));
    }

    @GetMapping("/api/queue/me")
    public CommonResponse<List<QueueResponse>> getMyQueues() {
        return CommonResponse.success("My queues retrieved.", queueService.getMyQueues());
    }

    @PatchMapping("/api/queue/{queueId}/cancel")
    public CommonResponse<QueueResponse> cancelQueue(@PathVariable Long queueId) {
        return CommonResponse.success("Queue cancelled.", queueService.cancelQueue(queueId));
    }
}
