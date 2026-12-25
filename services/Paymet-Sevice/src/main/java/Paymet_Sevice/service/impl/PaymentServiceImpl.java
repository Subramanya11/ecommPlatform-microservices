package com.ecommerce.payment_service.service.impl;

import com.ecommerce.payment_service.client.OrderClient;
import com.ecommerce.payment_service.dto.InitiatePaymentRequest;
import com.ecommerce.payment_service.dto.OrderDetailsResponse;
import com.ecommerce.payment_service.dto.PaymentResponse;
import com.ecommerce.payment_service.entity.Payment;
import com.ecommerce.payment_service.entity.PaymentStatus;
import com.ecommerce.payment_service.repository.PaymentRepository;
import com.ecommerce.payment_service.service.PaymentGateway;
import com.ecommerce.payment_service.service.PaymentService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.springframework.http.HttpStatus.*;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final PaymentGateway paymentGateway;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            OrderClient orderClient,
            PaymentGateway paymentGateway
    ) {
        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
        this.paymentGateway = paymentGateway;
    }

    @Override
    @Transactional
    public PaymentResponse initiatePayment(
            InitiatePaymentRequest request
    ) {

        // 1. Retrieve order details from Order Service.
        OrderDetailsResponse order =
                orderClient.getOrder(request.orderId());

        // 2. Validate order status.
        if (!"PENDING_PAYMENT".equals(order.status())) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Order is not eligible for payment"
            );
        }

        // 3. Check for an existing payment.
        Optional<Payment> existingPayment =
                paymentRepository.findByOrderId(request.orderId());

        if (existingPayment.isPresent()) {

            Payment existing = existingPayment.get();

            if (existing.getStatus() == PaymentStatus.SUCCESS) {
                throw new ResponseStatusException(
                        CONFLICT,
                        "Payment already completed for this order"
                );
            }

            if (existing.getStatus() == PaymentStatus.INITIATED) {
                throw new ResponseStatusException(
                        CONFLICT,
                        "Payment is already being processed"
                );
            }
        }

        // 4. Create payment using the trusted order amount.
        Payment payment = new Payment();

        payment.setOrderId(order.orderId());
        payment.setAmount(order.totalAmount());
        payment.setStatus(PaymentStatus.INITIATED);

        payment = paymentRepository.save(payment);

        // 5. Process payment through the payment provider.
        PaymentGateway.PaymentResult result =
                paymentGateway.processPayment(
                        order.orderId(),
                        order.totalAmount()
                );

        // 6. Update payment result.
        if (result.successful()) {
            payment.setStatus(PaymentStatus.SUCCESS);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        payment.setPaymentReference(result.reference());

        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }

    @Override
    public PaymentResponse getPaymentById(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND,
                        "Payment not found"
                ));

        return mapToResponse(payment);
    }

    @Override
    public PaymentResponse getPaymentByOrderId(Long orderId) {

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND,
                        "Payment not found for this order"
                ));

        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getPaymentReference(),
                payment.getCreatedAt()
        );
    }
}