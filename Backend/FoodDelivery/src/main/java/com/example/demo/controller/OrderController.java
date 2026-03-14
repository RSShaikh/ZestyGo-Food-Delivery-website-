package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.OrderRequest;
import com.example.demo.model.OrderResponse;
import com.example.demo.model.OrderStatus;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.OrderService;
import com.example.demo.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final OrderRepository orderRepository;

    public OrderController(OrderService orderService, PaymentService paymentService, OrderRepository orderRepository) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.orderRepository = orderRepository;
    }

    // ✅ Place a new order and generate Razorpay order ID
    @PostMapping("/place")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest request) {
        // Step 1: Save order in DB (without Razorpay ID yet)
        OrderResponse response = orderService.placeOrder(request);

        // Step 2: Create Razorpay order
        try {
            Order razorpayOrder = paymentService.createRazorpayOrder(
                    response.getTotalAmount().intValue(),
                    "order_rcpt_" + response.getId()
            );

            // Step 3: Persist Razorpay order ID in DB
            orderService.updateOrderRazorpayId(response.getId(), razorpayOrder.get("id"));

            // Step 4: Attach Razorpay order ID to response DTO
            response.setRazorpayOrderId(razorpayOrder.get("id"));

        } catch (RazorpayException e) {
            return ResponseEntity.internalServerError()
                    .body(null); // or return a custom error DTO
        }

        return ResponseEntity.ok(response);
    }

    // ✅ Get all orders for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByUser(@PathVariable Long userId) {
        List<OrderResponse> orders = orderService.getOrdersByUser(userId);
        return ResponseEntity.ok(orders);
    }

    // ✅ Update order status (admin use)
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, String> payload) {
        String newStatus = payload.get("status");
        com.example.demo.model.Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.valueOf(newStatus));
        orderRepository.save(order);
        return ResponseEntity.ok(orderService.toDto(order));
    }
    
 // ✅ Admin: fetch all orders 
    @GetMapping 
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
    	List<com.example.demo.model.Order> orders = orderRepository.findAll(); 
    	List<OrderResponse> dtos = orders.stream() 
    			.map(orderService::toDto)
    			.toList();
    	return ResponseEntity.ok(dtos);
    	}

    
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long orderId) {
        com.example.demo.model.Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return ResponseEntity.ok(orderService.toDto(order));
    }

}
