package com.payguard.api.payment.service;

import com.payguard.api.payment.dto.request.OrderRequest;
import com.payguard.api.payment.dto.response.OrderResponse;

public interface RazorpayPaymentService {
    OrderResponse createOrder(OrderRequest request);
    void completePayment(String paymentId, String orderId);
}
