package com.example.demo.service;
import java.time.LocalDateTime;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.Payment;
import com.example.demo.model.PaymentStatus;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.PaymentRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import jakarta.transaction.Transactional;

@Service
public class PaymentService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
        @Value("${razorpay.key_id}") String keyId,
        @Value("${razorpay.key_secret}") String keySecret,
        PaymentRepository paymentRepository,
        OrderRepository orderRepository
    ) throws RazorpayException {
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public com.razorpay.Order createRazorpayOrder(int amount, String receiptId) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount * 100);
        orderRequest.put("currency", "INR");
        orderRequest.put("payment_capture", 1);
        orderRequest.put("receipt", receiptId);
        return razorpayClient.orders.create(orderRequest);
    }

    @Transactional
    public Payment savePayment(Payment payment) {
        payment.setCreatedAt(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);

        Order order = saved.getOrder();
        if (order != null) {
            updateOrderStatus(order, saved.getStatus());
            orderRepository.save(order);
        }
        return saved;
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id).orElse(null);
    }

    public Payment getPaymentByPaymentId(String paymentId) {
        return paymentRepository.findByPaymentId(paymentId);
    }

    @Transactional
    public void updatePaymentStatus(String paymentId, PaymentStatus status) {
        Payment payment = paymentRepository.findByPaymentId(paymentId);
        if (payment != null) {
            payment.setStatus(status);
            Order order = payment.getOrder();
            if (order != null) {
                updateOrderStatus(order, status);
                orderRepository.save(order);
            }
            paymentRepository.save(payment);
        }
    }

    private void updateOrderStatus(Order order, PaymentStatus status) {
        if (status == PaymentStatus.SUCCESS) {
            order.setStatus(OrderStatus.CONFIRMED);
        } else if (status == PaymentStatus.FAILED) {
            order.setStatus(OrderStatus.FAILED);
        } else {
            order.setStatus(OrderStatus.PENDING);
        }
    }
}
