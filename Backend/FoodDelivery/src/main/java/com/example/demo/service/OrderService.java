package com.example.demo.service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.DeliveryDto;
import com.example.demo.model.MenuItem;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderItemDto;
import com.example.demo.model.OrderRequest;
import com.example.demo.model.OrderResponse;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PaymentDto;
import com.example.demo.model.User;
import com.example.demo.repository.MenuItemRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;
    private final RazorpayClient razorpayClient;

    public OrderService(OrderRepository orderRepository,
                        MenuItemRepository menuItemRepository,
                        UserRepository userRepository,
                        @Value("${razorpay.key_id}") String keyId,
                        @Value("${razorpay.key_secret}") String keySecret)throws RazorpayException {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
    }

    /**
     * Place a new order based on the incoming OrderRequest DTO.
     * Converts DTO -> JPA entity -> saves -> returns DTO response.
     */
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        // Build Order entity
        Order order = new Order();
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setCustomerDetails(request.getCustomerDetails());

        // ✅ Resolve userId into User entity
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        order.setUser(user);

        if (request.getRestaurantId() == null) { 
        	throw new RuntimeException("Order must include restaurant information"); 
        	} 
        order.setRestaurantId(request.getRestaurantId());

        // Map DTO items -> OrderItem entities
        List<OrderItem> items = request.getOrderItems().stream().map(dto -> {
            OrderItem item = new OrderItem();
            MenuItem menuItem = menuItemRepository.findById(dto.getMenuItemId())
                    .orElseThrow(() -> new RuntimeException("MenuItem not found: " + dto.getMenuItemId()));
            item.setMenuItem(menuItem);
            item.setQuantity(dto.getQuantity());
            item.setPrice(dto.getPrice());
            item.setOrder(order);
            return item;
        }).collect(Collectors.toList());

        order.setOrderItems(items);

        // Calculate total from items (backend is source of truth)
        double total = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);

        try { JSONObject options = new JSONObject(); 
        options.put("amount", (int)(total * 100)); // amount in paise 
        options.put("currency", "INR"); 
        options.put("receipt", "order_rcpt_" + saved.getId());
        com.razorpay.Order razorpayOrder = razorpayClient.orders.create(options); 
        saved.setRazorpayOrderId(razorpayOrder.get("id")); 
        orderRepository.save(saved); 
        System.out.println("Saved Razorpay Order ID: " + saved.getRazorpayOrderId());
        }
        catch (RazorpayException e) { 
        	throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage()); 
        	} 
        // ✅ Return DTO instead of entity 
        return toDto(saved); 
        }

    /**
     * Convert Order entity -> OrderResponse DTO
     */
    public OrderResponse toDto(Order order) {
        OrderResponse dto = new OrderResponse();
        dto.setId(order.getId());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setCustomerDetails(order.getCustomerDetails());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus().name());
        dto.setRazorpayOrderId(order.getRazorpayOrderId());

        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
            dto.setUserName(order.getUser().getFullName());
            dto.setUserEmail(order.getUser().getEmail());
        }

        // map items
        List<OrderItemDto> items = order.getOrderItems().stream()
            .map(i -> {
                OrderItemDto dtoItem = new OrderItemDto();
                dtoItem.setMenuItemId(i.getMenuItem().getId());
                dtoItem.setMenuItemName(i.getMenuItem().getItemName());
                dtoItem.setQuantity(i.getQuantity());
                dtoItem.setPrice(i.getPrice());
                return dtoItem;
            }).collect(Collectors.toList());
        dto.setOrderItems(items);

        // map payment
        if (order.getPayment() != null) {
            PaymentDto paymentDto = new PaymentDto();
            paymentDto.setPaymentId(order.getPayment().getPaymentId());
            paymentDto.setRazorpayOrderId(order.getPayment().getRazorpayOrderId());
            paymentDto.setStatus(order.getPayment().getStatus().name());
            paymentDto.setMethod(order.getPayment().getMethod());
            paymentDto.setBank(order.getPayment().getBank());
            paymentDto.setWallet(order.getPayment().getWallet());
            dto.setPayment(paymentDto);
        }

        // ✅ map delivery
        if (order.getDelivery() != null) {
            DeliveryDto deliveryDto = new DeliveryDto();
            deliveryDto.setId(order.getDelivery().getId());
            deliveryDto.setStatus(order.getDelivery().getStatus().name());
            deliveryDto.setDeliveryPersonId(order.getDelivery().getDeliveryPerson().getId());
            deliveryDto.setDeliveryPersonName(order.getDelivery().getDeliveryPerson().getFullName());
            deliveryDto.setAssignedAt(order.getDelivery().getAssignedAt());
            deliveryDto.setDeliveredAt(order.getDelivery().getDeliveredAt());
            dto.setDelivery(deliveryDto);
        }


        return dto;
    }


    /**
     * Get all orders for a given user.
     */
    public List<OrderResponse> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Update order status safely.
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(Enum.valueOf(OrderStatus.class, status));
        Order updated = orderRepository.save(order);
        return toDto(updated);
    }
    
    @Transactional
    public void updateOrderRazorpayId(Long orderId, String razorpayOrderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setRazorpayOrderId(razorpayOrderId);
        orderRepository.save(order);
    }

}
