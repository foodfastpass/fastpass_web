package com.fastpass.fastpass.service;

import com.fastpass.auth.security.CustomUserDetails;
import com.fastpass.fastpass.dto.FastPassOrderConfirmRequest;
import com.fastpass.fastpass.dto.FastPassOrderCreateRequest;
import com.fastpass.fastpass.dto.FastPassOrderCreateResponse;
import com.fastpass.fastpass.dto.FastPassOrderResponse;
import com.fastpass.fastpass.entity.FastPassOrder;
import com.fastpass.fastpass.entity.FastPassProduct;
import com.fastpass.fastpass.enums.FastPassProductStatus;
import com.fastpass.fastpass.enums.PaymentStatus;
import com.fastpass.fastpass.repository.FastPassOrderRepository;
import com.fastpass.fastpass.repository.FastPassProductRepository;
import com.fastpass.payment.service.MockPaymentService;
import com.fastpass.qrcode.service.QrCodeService;
import com.fastpass.queue.entity.QueueEntry;
import com.fastpass.queue.enums.QueueStatus;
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

@Service
@RequiredArgsConstructor
@Transactional
public class FastPassOrderService {

    private final FastPassOrderRepository fastPassOrderRepository;
    private final FastPassProductRepository fastPassProductRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final MockPaymentService mockPaymentService;
    private final QrCodeService qrCodeService;

    public FastPassOrderCreateResponse createOrder(FastPassOrderCreateRequest request) {
        CustomUserDetails currentUser = getCurrentUser();
        requireRole(currentUser, UserRole.CUSTOMER);

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));
        if (restaurant.getStatus() != RestaurantStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved restaurants can sell FastPass products.");
        }

        FastPassProduct product = fastPassProductRepository
                .findByIdAndRestaurantId(request.getProductId(), request.getRestaurantId())
                .orElseThrow(() -> new IllegalArgumentException("FastPass product not found."));
        validateProductAvailable(product);

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        FastPassOrder order = fastPassOrderRepository.save(
                FastPassOrder.create(user, restaurant, product, request.getPartySize())
        );
        String paymentUrl = mockPaymentService.createPaymentUrl(order.getId(), order.getAmount());

        return FastPassOrderCreateResponse.of(
                order.getId(),
                order.getAmount(),
                order.getPaymentStatus(),
                paymentUrl
        );
    }

    public FastPassOrderResponse confirmOrder(Long orderId, FastPassOrderConfirmRequest request) {
        CustomUserDetails currentUser = getCurrentUser();
        requireRole(currentUser, UserRole.CUSTOMER);

        FastPassOrder order = fastPassOrderRepository.findByIdAndUserId(orderId, currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("FastPass order not found."));
        if (order.getPaymentStatus() != PaymentStatus.READY) {
            throw new IllegalArgumentException("Only ready orders can be confirmed.");
        }

        FastPassProduct product = order.getProduct();
        validateProductAvailable(product);

        if (!mockPaymentService.confirmPayment(request.getPaymentKey())) {
            throw new IllegalArgumentException("Payment confirmation failed.");
        }

        product.decreaseAvailableCount();
        QueueEntry queueEntry = queueEntryRepository.save(QueueEntry.createFastPass(
                order.getRestaurant(),
                order.getUser(),
                resolvePartySize(order),
                getNextQueueNumber(order.getRestaurant().getId()),
                getFastPassEstimatedWaitMinutes(order.getRestaurant().getId())
        ));
        qrCodeService.createQrForQueue(queueEntry);
        order.confirmPayment(request.getPaymentKey(), queueEntry);

        return FastPassOrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<FastPassOrderResponse> getMyOrders() {
        CustomUserDetails currentUser = getCurrentUser();
        requireRole(currentUser, UserRole.CUSTOMER);

        return fastPassOrderRepository.findByUserId(currentUser.getId())
                .stream()
                .sorted(Comparator.comparing(FastPassOrder::getOrderedAt).reversed())
                .map(FastPassOrderResponse::from)
                .toList();
    }

    public FastPassOrderResponse cancelOrder(Long orderId) {
        CustomUserDetails currentUser = getCurrentUser();
        requireRole(currentUser, UserRole.CUSTOMER);

        FastPassOrder order = fastPassOrderRepository.findByIdAndUserId(orderId, currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("FastPass order not found."));
        order.cancel();

        return FastPassOrderResponse.from(order);
    }

    private void validateProductAvailable(FastPassProduct product) {
        if (product.getStatus() != FastPassProductStatus.ACTIVE) {
            throw new IllegalArgumentException("FastPass product is inactive.");
        }

        if (product.getAvailableCount() <= 0) {
            throw new IllegalArgumentException("FastPass product is sold out.");
        }
    }

    private Integer getNextQueueNumber(Long restaurantId) {
        return queueEntryRepository.findTopByRestaurantIdOrderByQueueNumberDesc(restaurantId)
                .map(QueueEntry::getQueueNumber)
                .map(queueNumber -> queueNumber + 1)
                .orElse(1);
    }

    private Integer getFastPassEstimatedWaitMinutes(Long restaurantId) {
        long waitingCount = queueEntryRepository.countByRestaurantIdAndStatus(restaurantId, QueueStatus.WAITING);
        return Math.max(5, Math.toIntExact(waitingCount * 5));
    }

    private Integer resolvePartySize(FastPassOrder order) {
        return order.getPartySize();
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
}
