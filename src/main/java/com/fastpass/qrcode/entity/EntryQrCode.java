package com.fastpass.qrcode.entity;

import com.fastpass.qrcode.enums.QrStatus;
import com.fastpass.queue.entity.QueueEntry;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
@Table(name = "entry_qr_codes")
public class EntryQrCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "queue_entry_id", nullable = false, unique = true)
    private QueueEntry queueEntry;

    @Column(nullable = false, unique = true)
    private String qrToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QrStatus status;

    @Column(nullable = false)
    private LocalDateTime expiredAt;

    private LocalDateTime usedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private EntryQrCode(QueueEntry queueEntry, String qrToken, LocalDateTime expiredAt) {
        this.queueEntry = queueEntry;
        this.qrToken = qrToken;
        this.status = QrStatus.ACTIVE;
        this.expiredAt = expiredAt;
    }

    public static EntryQrCode create(QueueEntry queueEntry, String qrToken, LocalDateTime expiredAt) {
        return new EntryQrCode(queueEntry, qrToken, expiredAt);
    }

    public void use() {
        if (this.status != QrStatus.ACTIVE) {
            throw new IllegalArgumentException("QR code is not active.");
        }

        if (this.expiredAt.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("QR code is expired.");
        }

        this.status = QrStatus.USED;
        this.usedAt = LocalDateTime.now();
    }

    public void expire() {
        this.status = QrStatus.EXPIRED;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
