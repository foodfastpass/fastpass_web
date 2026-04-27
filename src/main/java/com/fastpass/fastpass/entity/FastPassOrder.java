package com.fastpass.fastpass.entity;

import com.fastpass.fastpass.enums.PaymentStatus;
import com.fastpass.queue.entity.QueueEntry;
import com.fastpass.restaurant.entity.Restaurant;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "fast_pass_orders")
public class FastPassOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private FastPassProduct product;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "queue_entry_id")
    private QueueEntry queueEntry;

    @Column(nullable = false)
    private Integer amount;

    @Column(nullable = false)
    private Integer partySize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    private String paymentKey;
    private LocalDateTime orderedAt;
    private LocalDateTime paidAt;
    private LocalDateTime cancelledAt;

    private FastPassOrder(
            User user,
            Restaurant restaurant,
            FastPassProduct product,
            Integer amount,
            Integer partySize
    ) {
        this.user = user;
        this.restaurant = restaurant;
        this.product = product;
        this.amount = amount;
        this.partySize = partySize;
        this.paymentStatus = PaymentStatus.READY;
    }

    public static FastPassOrder create(User user, Restaurant restaurant, FastPassProduct product) {
        return new FastPassOrder(user, restaurant, product, product.getPrice(), 1);
    }

    public static FastPassOrder create(User user, Restaurant restaurant, FastPassProduct product, Integer partySize) {
        return new FastPassOrder(user, restaurant, product, product.getPrice(), partySize);
    }

    public void confirmPayment(String paymentKey, QueueEntry queueEntry) {
        if (this.paymentStatus != PaymentStatus.READY) {
            throw new IllegalArgumentException("Only ready orders can be confirmed.");
        }

        this.paymentStatus = PaymentStatus.PAID;
        this.paymentKey = paymentKey;
        this.queueEntry = queueEntry;
        this.paidAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.paymentStatus != PaymentStatus.READY) {
            throw new IllegalArgumentException("Only ready orders can be cancelled.");
        }

        this.paymentStatus = PaymentStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        this.orderedAt = LocalDateTime.now();
    }
}
