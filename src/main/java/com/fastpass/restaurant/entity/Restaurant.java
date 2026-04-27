package com.fastpass.restaurant.entity;

import com.fastpass.restaurant.dto.RestaurantCreateRequest;
import com.fastpass.restaurant.dto.RestaurantUpdateRequest;
import com.fastpass.restaurant.enums.RestaurantStatus;
import com.fastpass.user.entity.User;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    private String phone;

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalTime openTime;

    private LocalTime closeTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RestaurantStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private Restaurant(
            User owner,
            String name,
            String address,
            String phone,
            String description,
            LocalTime openTime,
            LocalTime closeTime,
            RestaurantStatus status
    ) {
        this.owner = owner;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.description = description;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.status = status;
    }

    public static Restaurant create(User owner, RestaurantCreateRequest request) {
        return new Restaurant(
                owner,
                request.getName(),
                request.getAddress(),
                request.getPhone(),
                request.getDescription(),
                request.getOpenTime(),
                request.getCloseTime(),
                RestaurantStatus.PENDING
        );
    }

    public static Restaurant create(
            User owner,
            String name,
            String address,
            String phone,
            String description,
            LocalTime openTime,
            LocalTime closeTime,
            RestaurantStatus status
    ) {
        return new Restaurant(owner, name, address, phone, description, openTime, closeTime, status);
    }

    public void approve() {
        this.status = RestaurantStatus.APPROVED;
    }

    public void reject() {
        this.status = RestaurantStatus.REJECTED;
    }

    public void updateInfo(RestaurantUpdateRequest request) {
        this.name = request.getName();
        this.address = request.getAddress();
        this.phone = request.getPhone();
        this.description = request.getDescription();
        this.openTime = request.getOpenTime();
        this.closeTime = request.getCloseTime();
    }

    public void close() {
        this.status = RestaurantStatus.CLOSED;
    }

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
