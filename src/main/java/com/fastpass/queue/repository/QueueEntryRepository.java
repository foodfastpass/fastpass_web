package com.fastpass.queue.repository;

import com.fastpass.queue.entity.QueueEntry;
import com.fastpass.queue.enums.QueueStatus;
import com.fastpass.queue.enums.QueueType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface QueueEntryRepository extends JpaRepository<QueueEntry, Long> {

    List<QueueEntry> findByRestaurantIdAndStatusOrderByCreatedAtAsc(Long restaurantId, QueueStatus status);

    List<QueueEntry> findByUserIdAndStatus(Long userId, QueueStatus status);

    long countByRestaurantIdAndStatus(Long restaurantId, QueueStatus status);

    long countByRestaurantIdAndQueueTypeAndStatus(Long restaurantId, QueueType queueType, QueueStatus status);

    Optional<QueueEntry> findTopByRestaurantIdOrderByQueueNumberDesc(Long restaurantId);

    boolean existsByRestaurantIdAndUserIdAndStatusIn(
            Long restaurantId,
            Long userId,
            Collection<QueueStatus> statuses
    );
}
