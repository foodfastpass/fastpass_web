package com.fastpass.common.init;

import com.fastpass.fastpass.entity.FastPassProduct;
import com.fastpass.fastpass.enums.FastPassProductStatus;
import com.fastpass.fastpass.repository.FastPassProductRepository;
import com.fastpass.restaurant.entity.Restaurant;
import com.fastpass.restaurant.enums.RestaurantStatus;
import com.fastpass.restaurant.repository.RestaurantRepository;
import com.fastpass.user.entity.User;
import com.fastpass.user.enums.UserRole;
import com.fastpass.user.enums.UserStatus;
import com.fastpass.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.data-initializer.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@fastpass.com";
    private static final String OWNER_EMAIL = "owner@fastpass.com";
    private static final String CUSTOMER_EMAIL = "customer@fastpass.com";
    private static final String TEST_RESTAURANT_NAME = "테스트 맛집";
    private static final String TEST_FAST_PASS_PRODUCT_NAME = "점심 패스트패스";

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final FastPassProductRepository fastPassProductRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        createUserIfNotExists(
                ADMIN_EMAIL,
                "admin1234!",
                "관리자",
                "010-0000-0001",
                UserRole.ADMIN
        );
        User owner = createUserIfNotExists(
                OWNER_EMAIL,
                "owner1234!",
                "테스트점주",
                "010-0000-0002",
                UserRole.OWNER
        );
        createUserIfNotExists(
                CUSTOMER_EMAIL,
                "customer1234!",
                "테스트고객",
                "010-0000-0003",
                UserRole.CUSTOMER
        );

        Restaurant restaurant = createRestaurantIfNotExists(owner);
        createFastPassProductIfNotExists(restaurant);
    }

    private User createUserIfNotExists(
            String email,
            String rawPassword,
            String name,
            String phone,
            UserRole role
    ) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.save(User.create(
                        email,
                        passwordEncoder.encode(rawPassword),
                        name,
                        phone,
                        role,
                        UserStatus.ACTIVE
                )));
    }

    private Restaurant createRestaurantIfNotExists(User owner) {
        return restaurantRepository.findByName(TEST_RESTAURANT_NAME)
                .orElseGet(() -> restaurantRepository.save(Restaurant.create(
                        owner,
                        TEST_RESTAURANT_NAME,
                        "부산광역시 해운대구 테스트로 1",
                        "051-000-0000",
                        "패스트패스 테스트 음식점입니다.",
                        LocalTime.of(11, 0),
                        LocalTime.of(22, 0),
                        RestaurantStatus.APPROVED
                )));
    }

    private void createFastPassProductIfNotExists(Restaurant restaurant) {
        if (fastPassProductRepository.existsByRestaurantIdAndName(restaurant.getId(), TEST_FAST_PASS_PRODUCT_NAME)) {
            return;
        }

        fastPassProductRepository.save(FastPassProduct.create(
                restaurant,
                TEST_FAST_PASS_PRODUCT_NAME,
                5000,
                20,
                20,
                LocalTime.of(11, 0),
                LocalTime.of(14, 0),
                FastPassProductStatus.ACTIVE
        ));
    }
}
