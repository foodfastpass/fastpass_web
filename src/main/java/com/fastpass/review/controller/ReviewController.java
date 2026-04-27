package com.fastpass.review.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.review.dto.ReviewCreateRequest;
import com.fastpass.review.dto.ReviewResponse;
import com.fastpass.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/restaurants/{restaurantId}/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public CommonResponse<List<ReviewResponse>> getRestaurantReviews(@PathVariable Long restaurantId) {
        return CommonResponse.success("Reviews retrieved.", reviewService.getRestaurantReviews(restaurantId));
    }

    @PostMapping
    public CommonResponse<ReviewResponse> createReview(
            @PathVariable Long restaurantId,
            @Valid @RequestBody ReviewCreateRequest request
    ) {
        return CommonResponse.success("Review created.", reviewService.createReview(restaurantId, request));
    }
}
