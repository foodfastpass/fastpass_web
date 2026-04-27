package com.fastpass.fastpass.repository;

import com.fastpass.fastpass.entity.FastPassProduct;
import com.fastpass.fastpass.enums.FastPassProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FastPassProductRepository extends JpaRepository<FastPassProduct, Long> {

    List<FastPassProduct> findByRestaurantIdAndStatus(Long restaurantId, FastPassProductStatus status);

    Optional<FastPassProduct> findByIdAndRestaurantId(Long productId, Long restaurantId);

    boolean existsByRestaurantIdAndName(Long restaurantId, String name);
}
