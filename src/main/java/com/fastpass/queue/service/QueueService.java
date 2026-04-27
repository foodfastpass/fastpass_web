package com.fastpass.queue.service;

import com.fastpass.auth.security.CustomUserDetails;
import com.fastpass.queue.dto.OwnerQueueListResponse;
import com.fastpass.queue.dto.QueueJoinRequest;
import com.fastpass.queue.dto.QueueResponse;
import com.fastpass.queue.entity.QueueEntry;
import com.fastpass.queue.enums.QueueStatus;
import com.fastpass.queue.enums.QueueType;
import com.fastpass.queue.repository.QueueEntryRepository;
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

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional
public class QueueService {

    private static final List<QueueStatus> ACTIVE_STATUSES = List.of(QueueStatus.WAITING, QueueStatus.CALLED);

    private final QueueEntryRepository queueEntryRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public QueueResponse joinNormalQueue(Long restaurantId, QueueJoinRequest request) {
        CustomUserDetails currentUser = getCurrentUser();
        requireRole(currentUser, UserRole.CUSTOMER);

        Restaurant restaurant = getRestaurant(restaurantId);
        if (restaurant.getStatus() != RestaurantStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved restaurants can accept queues.");
        }

        if (queueEntryRepository.existsByRestaurantIdAndUserIdAndStatusIn(
                restaurantId,
                currentUser.getId(),
                ACTIVE_STATUSES
        )) {
            throw new IllegalArgumentException("Already joined this restaurant queue.");
        }

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        Integer queueNumber = getNextQueueNumber(restaurantId);
        Integer estimatedWaitMinutes = Math.toIntExact(
                queueEntryRepository.countByRestaurantIdAndStatus(restaurantId, QueueStatus.WAITING) * 5
        );

        QueueEntry queueEntry = QueueEntry.createNormal(
                restaurant,
                user,
                request.getPartySize(),
                queueNumber,
                estimatedWaitMinutes
        );

        return QueueResponse.from(queueEntryRepository.save(queueEntry));
    }

    @Transactional(readOnly = true)
    public List<QueueResponse> getMyQueues() {
        CustomUserDetails currentUser = getCurrentUser();
        requireRole(currentUser, UserRole.CUSTOMER);

        return Stream.concat(
                        queueEntryRepository.findByUserIdAndStatus(currentUser.getId(), QueueStatus.WAITING).stream(),
                        queueEntryRepository.findByUserIdAndStatus(currentUser.getId(), QueueStatus.CALLED).stream()
                )
                .sorted(Comparator.comparing(QueueEntry::getCreatedAt))
                .map(QueueResponse::from)
                .toList();
    }

    public QueueResponse cancelQueue(Long queueId) {
        CustomUserDetails currentUser = getCurrentUser();
        requireRole(currentUser, UserRole.CUSTOMER);

        QueueEntry queueEntry = getQueueEntry(queueId);
        if (!queueEntry.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Cannot cancel another user's queue.");
        }

        queueEntry.cancel();
        return QueueResponse.from(queueEntry);
    }

    @Transactional(readOnly = true)
    public OwnerQueueListResponse getOwnerQueue(Long restaurantId) {
        CustomUserDetails currentUser = getCurrentUser();
        Restaurant restaurant = getRestaurant(restaurantId);
        validateRestaurantOwner(restaurant, currentUser);

        List<QueueEntry> waitingEntries = queueEntryRepository
                .findByRestaurantIdAndStatusOrderByCreatedAtAsc(restaurantId, QueueStatus.WAITING)
                .stream()
                .sorted(Comparator
                        .comparing(QueueService::queueTypePriority)
                        .thenComparing(QueueEntry::getCreatedAt))
                .toList();

        long waitingCount = queueEntryRepository.countByRestaurantIdAndStatus(restaurantId, QueueStatus.WAITING);
        long fastPassCount = queueEntryRepository.countByRestaurantIdAndQueueTypeAndStatus(
                restaurantId,
                QueueType.FAST_PASS,
                QueueStatus.WAITING
        );
        long normalCount = queueEntryRepository.countByRestaurantIdAndQueueTypeAndStatus(
                restaurantId,
                QueueType.NORMAL,
                QueueStatus.WAITING
        );

        return OwnerQueueListResponse.of(
                restaurantId,
                waitingCount,
                fastPassCount,
                normalCount,
                waitingEntries.stream().map(QueueResponse::from).toList()
        );
    }

    public QueueResponse callQueue(Long queueId) {
        QueueEntry queueEntry = getQueueEntry(queueId);
        validateRestaurantOwner(queueEntry.getRestaurant(), getCurrentUser());
        queueEntry.call();
        return QueueResponse.from(queueEntry);
    }

    public QueueResponse enterQueue(Long queueId) {
        QueueEntry queueEntry = getQueueEntry(queueId);
        validateRestaurantOwner(queueEntry.getRestaurant(), getCurrentUser());
        queueEntry.enter();
        return QueueResponse.from(queueEntry);
    }

    public QueueResponse noShowQueue(Long queueId) {
        QueueEntry queueEntry = getQueueEntry(queueId);
        validateRestaurantOwner(queueEntry.getRestaurant(), getCurrentUser());
        queueEntry.noShow();
        return QueueResponse.from(queueEntry);
    }

    private Integer getNextQueueNumber(Long restaurantId) {
        return queueEntryRepository.findTopByRestaurantIdOrderByQueueNumberDesc(restaurantId)
                .map(QueueEntry::getQueueNumber)
                .map(queueNumber -> queueNumber + 1)
                .orElse(1);
    }

    private Restaurant getRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));
    }

    private QueueEntry getQueueEntry(Long queueId) {
        return queueEntryRepository.findById(queueId)
                .orElseThrow(() -> new IllegalArgumentException("Queue entry not found."));
    }

    private void validateRestaurantOwner(Restaurant restaurant, CustomUserDetails currentUser) {
        if (currentUser.getRole() == UserRole.ADMIN) {
            return;
        }

        if (currentUser.getRole() != UserRole.OWNER) {
            throw new AccessDeniedException("Only owners or admins can manage queues.");
        }

        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Cannot manage another owner's restaurant queue.");
        }
    }

    private void requireRole(CustomUserDetails currentUser, UserRole role) {
        if (currentUser.getRole() != role) {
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

    private static int queueTypePriority(QueueEntry queueEntry) {
        return queueEntry.getQueueType() == QueueType.FAST_PASS ? 0 : 1;
    }
}
