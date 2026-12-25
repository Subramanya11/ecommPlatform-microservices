package com.ecommerce.payment_service.service;

import com.ecommerce.payment_service.dto.InitiatePaymentRequest;
import com.ecommerce.payment_service.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse initiatePayment(
            InitiatePaymentRequest request
    );

    PaymentResponse getPaymentById(Long paymentId);

    PaymentResponse getPaymentByOrderId(Long orderId);
}