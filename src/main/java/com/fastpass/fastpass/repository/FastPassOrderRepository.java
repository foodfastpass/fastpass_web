package com.fastpass.fastpass.repository;

import com.fastpass.fastpass.entity.FastPassOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FastPassOrderRepository extends JpaRepository<FastPassOrder, Long> {

    List<FastPassOrder> findByUserId(Long userId);

    Optional<FastPassOrder> findByIdAndUserId(Long orderId, Long userId);
}
