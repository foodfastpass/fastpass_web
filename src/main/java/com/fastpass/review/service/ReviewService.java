package com.fastpass.review.service;

import com.fastpass.auth.security.CustomUserDetails;
import com.fastpass.restaurant.entity.Restaurant;
import com.fastpass.restaurant.enums.RestaurantStatus;
import com.fastpass.restaurant.repository.RestaurantRepository;
import com.fastpass.review.dto.ReviewCreateRequest;
import com.fastpass.review.dto.ReviewResponse;
import com.fastpass.review.entity.Review;
import com.fastpass.review.repository.ReviewRepository;
import com.fastpass.user.entity.User;
import com.fastpass.user.enums.UserRole;
import com.fastpass.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ReviewResponse> getRestaurantReviews(Long restaurantId) {
        Restaurant restaurant = getApprovedRestaurant(restaurantId);

        return reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurant.getId())
                .stream()
                .map(ReviewResponse::from)
                .toList();
    }

    public ReviewResponse createReview(Long restaurantId, ReviewCreateRequest request) {
        CustomUserDetails currentUser = getCurrentUser();
        if (currentUser.getRole() != UserRole.CUSTOMER) {
            throw new AccessDeniedException("Only customers can write reviews.");
        }

        Restaurant restaurant = getApprovedRestaurant(restaurantId);
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        Review review = Review.create(restaurant, user, request.getRating(), request.getContent());

        return ReviewResponse.from(reviewRepository.save(review));
    }

    private Restaurant getApprovedRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));

        if (restaurant.getStatus() != RestaurantStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved restaurants are available.");
        }

        return restaurant;
    }

    private CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new AccessDeniedException("Authentication required.");
        }

        return userDetails;
    }
}
