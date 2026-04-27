package com.fastpass.restaurant.service;

import com.fastpass.auth.security.CustomUserDetails;
import com.fastpass.restaurant.dto.RestaurantCreateRequest;
import com.fastpass.restaurant.dto.RestaurantResponse;
import com.fastpass.restaurant.dto.RestaurantUpdateRequest;
import com.fastpass.restaurant.entity.Restaurant;
import com.fastpass.restaurant.enums.RestaurantStatus;
import com.fastpass.restaurant.repository.RestaurantRepository;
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
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getApprovedRestaurants() {
        return restaurantRepository.findByStatus(RestaurantStatus.APPROVED)
                .stream()
                .map(RestaurantResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getApprovedRestaurant(Long restaurantId) {
        Restaurant restaurant = getRestaurant(restaurantId);

        if (restaurant.getStatus() != RestaurantStatus.APPROVED) {
            throw new IllegalArgumentException("Restaurant is not approved.");
        }

        return RestaurantResponse.from(restaurant);
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantForAdmin(Long restaurantId) {
        requireRole(UserRole.ADMIN);
        return RestaurantResponse.from(getRestaurant(restaurantId));
    }

    public RestaurantResponse createRestaurant(RestaurantCreateRequest request) {
        CustomUserDetails currentUser = getCurrentUser();

        if (currentUser.getRole() != UserRole.OWNER) {
            throw new AccessDeniedException("Only owners can create restaurants.");
        }

        User owner = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        Restaurant restaurant = Restaurant.create(owner, request);

        return RestaurantResponse.from(restaurantRepository.save(restaurant));
    }

    public RestaurantResponse updateRestaurant(Long restaurantId, RestaurantUpdateRequest request) {
        CustomUserDetails currentUser = getCurrentUser();
        Restaurant restaurant = getRestaurant(restaurantId);

        if (currentUser.getRole() == UserRole.OWNER && !restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Cannot update another owner's restaurant.");
        }

        if (currentUser.getRole() != UserRole.OWNER && currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Only owners or admins can update restaurants.");
        }

        restaurant.updateInfo(request);
        return RestaurantResponse.from(restaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getPendingRestaurants() {
        requireRole(UserRole.ADMIN);
        return restaurantRepository.findByStatus(RestaurantStatus.PENDING)
                .stream()
                .map(RestaurantResponse::from)
                .toList();
    }

    public RestaurantResponse approveRestaurant(Long restaurantId) {
        requireRole(UserRole.ADMIN);
        Restaurant restaurant = getRestaurant(restaurantId);
        restaurant.approve();
        return RestaurantResponse.from(restaurant);
    }

    public RestaurantResponse rejectRestaurant(Long restaurantId) {
        requireRole(UserRole.ADMIN);
        Restaurant restaurant = getRestaurant(restaurantId);
        restaurant.reject();
        return RestaurantResponse.from(restaurant);
    }

    private Restaurant getRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));
    }

    private void requireRole(UserRole role) {
        if (getCurrentUser().getRole() != role) {
            throw new AccessDeniedException("Access denied.");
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
