package com.fastpass.payment.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MockPaymentService {

    public String createPaymentUrl(Long orderId, Integer amount) {
        return "https://mock-payment.fastpass.local/pay?orderId=" + orderId + "&amount=" + amount;
    }

    public boolean confirmPayment(String paymentKey) {
        return StringUtils.hasText(paymentKey);
    }
}
