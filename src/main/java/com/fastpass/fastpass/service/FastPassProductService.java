package com.fastpass.fastpass.service;

import com.fastpass.auth.security.CustomUserDetails;
import com.fastpass.fastpass.dto.FastPassProductCreateRequest;
import com.fastpass.fastpass.dto.FastPassProductResponse;
import com.fastpass.fastpass.dto.FastPassProductUpdateRequest;
import com.fastpass.fastpass.entity.FastPassProduct;
import com.fastpass.fastpass.enums.FastPassProductStatus;
import com.fastpass.fastpass.repository.FastPassProductRepository;
import com.fastpass.restaurant.entity.Restaurant;
import com.fastpass.restaurant.enums.RestaurantStatus;
import com.fastpass.restaurant.repository.RestaurantRepository;
import com.fastpass.user.enums.UserRole;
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
public class FastPassProductService {

    private final FastPassProductRepository fastPassProductRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional(readOnly = true)
    public List<FastPassProductResponse> getActiveProducts(Long restaurantId) {
        Restaurant restaurant = getRestaurant(restaurantId);
        if (restaurant.getStatus() != RestaurantStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved restaurants can show FastPass products.");
        }

        return fastPassProductRepository.findByRestaurantIdAndStatus(restaurantId, FastPassProductStatus.ACTIVE)
                .stream()
                .map(FastPassProductResponse::from)
                .toList();
    }

    public FastPassProductResponse createProduct(Long restaurantId, FastPassProductCreateRequest request) {
        Restaurant restaurant = getRestaurant(restaurantId);
        validateRestaurantOwner(restaurant, getCurrentUser());

        FastPassProduct product = FastPassProduct.create(restaurant, request);
        return FastPassProductResponse.from(fastPassProductRepository.save(product));
    }

    public FastPassProductResponse updateProduct(Long productId, FastPassProductUpdateRequest request) {
        FastPassProduct product = fastPassProductRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("FastPass product not found."));
        validateRestaurantOwner(product.getRestaurant(), getCurrentUser());

        product.update(request);
        return FastPassProductResponse.from(product);
    }

    private Restaurant getRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));
    }

    private void validateRestaurantOwner(Restaurant restaurant, CustomUserDetails currentUser) {
        if (currentUser.getRole() == UserRole.ADMIN) {
            return;
        }

        if (currentUser.getRole() != UserRole.OWNER) {
            throw new AccessDeniedException("Only owners or admins can manage FastPass products.");
        }

        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Cannot manage another owner's restaurant product.");
        }
    }

    private CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new AccessDeniedException("Authentication required.");
        }

        return userDetails;
    }
}
