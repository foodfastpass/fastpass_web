package com.fastpass.queue.entity;

import com.fastpass.queue.enums.QueueStatus;
import com.fastpass.queue.enums.QueueType;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "queue_entries")
public class QueueEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer partySize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QueueType queueType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QueueStatus status;

    @Column(nullable = false)
    private Integer queueNumber;

    private Integer estimatedWaitMinutes;
    private LocalDateTime calledAt;
    private LocalDateTime enteredAt;
    private LocalDateTime cancelledAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private QueueEntry(
            Restaurant restaurant,
            User user,
            Integer partySize,
            QueueType queueType,
            Integer queueNumber,
            Integer estimatedWaitMinutes
    ) {
        this.restaurant = restaurant;
        this.user = user;
        this.partySize = partySize;
        this.queueType = queueType;
        this.status = QueueStatus.WAITING;
        this.queueNumber = queueNumber;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
    }

    public static QueueEntry createNormal(
            Restaurant restaurant,
            User user,
            Integer partySize,
            Integer queueNumber,
            Integer estimatedWaitMinutes
    ) {
        return new QueueEntry(restaurant, user, partySize, QueueType.NORMAL, queueNumber, estimatedWaitMinutes);
    }

    public static QueueEntry createFastPass(
            Restaurant restaurant,
            User user,
            Integer partySize,
            Integer queueNumber,
            Integer estimatedWaitMinutes
    ) {
        return new QueueEntry(restaurant, user, partySize, QueueType.FAST_PASS, queueNumber, estimatedWaitMinutes);
    }

    public void call() {
        validateStatus(QueueStatus.WAITING);
        this.status = QueueStatus.CALLED;
        this.calledAt = LocalDateTime.now();
    }

    public void enter() {
        validateWaitingOrCalled();
        this.status = QueueStatus.ENTERED;
        this.enteredAt = LocalDateTime.now();
    }

    public void cancel() {
        validateWaitingOrCalled();
        this.status = QueueStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
    }

    public void noShow() {
        validateWaitingOrCalled();
        this.status = QueueStatus.NO_SHOW;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    private void validateStatus(QueueStatus requiredStatus) {
        if (this.status != requiredStatus) {
            throw new IllegalArgumentException("Invalid queue status.");
        }
    }

    private void validateWaitingOrCalled() {
        if (this.status != QueueStatus.WAITING && this.status != QueueStatus.CALLED) {
            throw new IllegalArgumentException("Invalid queue status.");
        }
    }
}
