package com.fastpass.fastpass.entity;

import com.fastpass.fastpass.dto.FastPassProductCreateRequest;
import com.fastpass.fastpass.dto.FastPassProductUpdateRequest;
import com.fastpass.fastpass.enums.FastPassProductStatus;
import com.fastpass.restaurant.entity.Restaurant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "fast_pass_products")
public class FastPassProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private Integer maxDailyCount;

    @Column(nullable = false)
    private Integer availableCount;

    private LocalTime startTime;
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FastPassProductStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private FastPassProduct(
            Restaurant restaurant,
            String name,
            Integer price,
            Integer maxDailyCount,
            Integer availableCount,
            LocalTime startTime,
            LocalTime endTime,
            FastPassProductStatus status
    ) {
        this.restaurant = restaurant;
        this.name = name;
        this.price = price;
        this.maxDailyCount = maxDailyCount;
        this.availableCount = availableCount;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public static FastPassProduct create(Restaurant restaurant, FastPassProductCreateRequest request) {
        return new FastPassProduct(
                restaurant,
                request.getName(),
                request.getPrice(),
                request.getMaxDailyCount(),
                request.getAvailableCount(),
                request.getStartTime(),
                request.getEndTime(),
                FastPassProductStatus.ACTIVE
        );
    }

    public static FastPassProduct create(
            Restaurant restaurant,
            String name,
            Integer price,
            Integer maxDailyCount,
            Integer availableCount,
            LocalTime startTime,
            LocalTime endTime,
            FastPassProductStatus status
    ) {
        return new FastPassProduct(
                restaurant,
                name,
                price,
                maxDailyCount,
                availableCount,
                startTime,
                endTime,
                status
        );
    }

    public void update(FastPassProductUpdateRequest request) {
        if (request.getName() != null) {
            this.name = request.getName();
        }
        if (request.getPrice() != null) {
            validateMin(request.getPrice(), 0, "price");
            this.price = request.getPrice();
        }
        if (request.getMaxDailyCount() != null) {
            validateMin(request.getMaxDailyCount(), 1, "maxDailyCount");
            this.maxDailyCount = request.getMaxDailyCount();
        }
        if (request.getAvailableCount() != null) {
            validateMin(request.getAvailableCount(), 0, "availableCount");
            this.availableCount = request.getAvailableCount();
        }
        if (request.getStartTime() != null) {
            this.startTime = request.getStartTime();
        }
        if (request.getEndTime() != null) {
            this.endTime = request.getEndTime();
        }
        if (request.getStatus() != null) {
            this.status = request.getStatus();
        }
    }

    public void activate() {
        this.status = FastPassProductStatus.ACTIVE;
    }

    public void inactivate() {
        this.status = FastPassProductStatus.INACTIVE;
    }

    public void decreaseAvailableCount() {
        if (this.availableCount <= 0) {
            throw new IllegalArgumentException("FastPass product is sold out.");
        }

        this.availableCount -= 1;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    private void validateMin(Integer value, int min, String fieldName) {
        if (value < min) {
            throw new IllegalArgumentException(fieldName + " must be greater than or equal to " + min + ".");
        }
    }
}
