package com.ecommerce.payment_service.controller;

import com.ecommerce.payment_service.dto.InitiatePaymentRequest;
import com.ecommerce.payment_service.dto.PaymentResponse;
import com.ecommerce.payment_service.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse initiatePayment(
            @Valid @RequestBody InitiatePaymentRequest request
    ) {
        return paymentService.initiatePayment(request);
    }

    @GetMapping("/{id}")
    public PaymentResponse getPaymentById(
            @PathVariable Long id
    ) {
        return paymentService.getPaymentById(id);
    }

    @GetMapping("/order/{orderId}")
    public PaymentResponse getPaymentByOrderId(
            @PathVariable Long orderId
    ) {
        return paymentService.getPaymentByOrderId(orderId);
    }
}