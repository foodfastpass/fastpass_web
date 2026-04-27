package com.fastpass.qrcode.service;

import com.fastpass.auth.security.CustomUserDetails;
import com.fastpass.qrcode.dto.QrResponse;
import com.fastpass.qrcode.dto.QrVerifyRequest;
import com.fastpass.qrcode.dto.QrVerifyResponse;
import com.fastpass.qrcode.entity.EntryQrCode;
import com.fastpass.qrcode.enums.QrStatus;
import com.fastpass.qrcode.repository.EntryQrCodeRepository;
import com.fastpass.queue.entity.QueueEntry;
import com.fastpass.queue.enums.QueueStatus;
import com.fastpass.queue.repository.QueueEntryRepository;
import com.fastpass.user.enums.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class QrCodeService {

    private static final int QR_EXPIRATION_MINUTES = 30;

    private final EntryQrCodeRepository entryQrCodeRepository;
    private final QueueEntryRepository queueEntryRepository;

    public QrResponse createQrForQueue(QueueEntry queueEntry) {
        return entryQrCodeRepository.findByQueueEntryId(queueEntry.getId())
                .map(QrResponse::from)
                .orElseGet(() -> QrResponse.from(entryQrCodeRepository.save(EntryQrCode.create(
                        queueEntry,
                        generateUniqueToken(),
                        LocalDateTime.now().plusMinutes(QR_EXPIRATION_MINUTES)
                ))));
    }

    @Transactional(readOnly = true)
    public QrResponse getMyQr(Long queueId) {
        CustomUserDetails currentUser = getCurrentUser();
        requireRole(currentUser, UserRole.CUSTOMER);

        QueueEntry queueEntry = queueEntryRepository.findById(queueId)
                .orElseThrow(() -> new IllegalArgumentException("Queue entry not found."));
        if (!queueEntry.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Cannot access another user's QR code.");
        }

        EntryQrCode qrCode = entryQrCodeRepository.findByQueueEntryId(queueId)
                .orElseThrow(() -> new IllegalArgumentException("QR code not found."));

        return QrResponse.from(qrCode);
    }

    public QrVerifyResponse verifyQr(QrVerifyRequest request) {
        CustomUserDetails currentUser = getCurrentUser();
        requireOwnerOrAdmin(currentUser);

        return validateQr(request.getQrToken(), currentUser);
    }

    public QrVerifyResponse useQr(QrVerifyRequest request) {
        CustomUserDetails currentUser = getCurrentUser();
        requireOwnerOrAdmin(currentUser);

        QrValidation validation = validateQrCode(request.getQrToken(), currentUser);
        if (!validation.valid()) {
            return validation.response();
        }

        EntryQrCode qrCode = validation.qrCode();
        QueueEntry queueEntry = qrCode.getQueueEntry();
        qrCode.use();
        queueEntry.enter();

        return QrVerifyResponse.valid(queueEntry, "QR code used.");
    }

    private QrVerifyResponse validateQr(String qrToken, CustomUserDetails currentUser) {
        QrValidation validation = validateQrCode(qrToken, currentUser);
        return validation.response();
    }

    private QrValidation validateQrCode(String qrToken, CustomUserDetails currentUser) {
        EntryQrCode qrCode = entryQrCodeRepository.findByQrToken(qrToken)
                .orElse(null);
        if (qrCode == null) {
            return QrValidation.invalid(QrVerifyResponse.invalid("QR code not found."));
        }

        QueueEntry queueEntry = qrCode.getQueueEntry();
        validateRestaurantOwner(queueEntry, currentUser);

        if (qrCode.getStatus() != QrStatus.ACTIVE) {
            return QrValidation.invalid(qrCode, QrVerifyResponse.invalid(queueEntry, "QR code is not active."));
        }

        if (qrCode.getExpiredAt().isBefore(LocalDateTime.now())) {
            qrCode.expire();
            return QrValidation.invalid(qrCode, QrVerifyResponse.invalid(queueEntry, "QR code is expired."));
        }

        if (queueEntry.getStatus() != QueueStatus.WAITING && queueEntry.getStatus() != QueueStatus.CALLED) {
            return QrValidation.invalid(qrCode, QrVerifyResponse.invalid(queueEntry, "Queue entry is not waiting or called."));
        }

        return QrValidation.valid(qrCode, QrVerifyResponse.valid(queueEntry, "QR code is valid."));
    }

    private void validateRestaurantOwner(QueueEntry queueEntry, CustomUserDetails currentUser) {
        if (currentUser.getRole() == UserRole.ADMIN) {
            return;
        }

        if (!queueEntry.getRestaurant().getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Cannot access another restaurant's QR code.");
        }
    }

    private String generateUniqueToken() {
        String token;
        do {
            token = UUID.randomUUID().toString();
        } while (entryQrCodeRepository.existsByQrToken(token));

        return token;
    }

    private void requireRole(CustomUserDetails currentUser, UserRole role) {
        if (currentUser.getRole() != role) {
            throw new AccessDeniedException("Access denied.");
        }
    }

    private void requireOwnerOrAdmin(CustomUserDetails currentUser) {
        if (currentUser.getRole() != UserRole.OWNER && currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Only owners or admins can verify QR codes.");
        }
    }

    private CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new AccessDeniedException("Authentication required.");
        }

        return userDetails;
    }

    private record QrValidation(boolean valid, EntryQrCode qrCode, QrVerifyResponse response) {

        private static QrValidation valid(EntryQrCode qrCode, QrVerifyResponse response) {
            return new QrValidation(true, qrCode, response);
        }

        private static QrValidation invalid(QrVerifyResponse response) {
            return new QrValidation(false, null, response);
        }

        private static QrValidation invalid(EntryQrCode qrCode, QrVerifyResponse response) {
            return new QrValidation(false, qrCode, response);
        }
    }
}
