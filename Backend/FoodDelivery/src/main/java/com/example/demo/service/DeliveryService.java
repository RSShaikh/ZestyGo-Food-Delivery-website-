package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Delivery;
import com.example.demo.model.DeliveryStatus;
import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.User;
import com.example.demo.repository.DeliveryRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           OrderRepository orderRepository,
                           UserRepository userRepository) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // ✅ Assign delivery to an order
    @Transactional
    public Delivery assignDelivery(Long orderId, Long deliveryPersonId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        User deliveryPerson = userRepository.findById(deliveryPersonId)
                .orElseThrow(() -> new RuntimeException("Delivery person not found"));

        // Check if a delivery record already exists for this order
        Optional<Delivery> existing = deliveryRepository.findByOrderId(orderId);
        Delivery delivery = existing.orElse(new Delivery());

        delivery.setOrder(order);
        delivery.setDeliveryPerson(deliveryPerson);
        delivery.setStatus(DeliveryStatus.ASSIGNED);

        // ✅ Always set assignedAt when assigning
        delivery.setAssignedAt(LocalDateTime.now());

        return deliveryRepository.save(delivery);
    }

    // ✅ Update delivery status
    @Transactional
    public Delivery updateStatus(Long deliveryId, DeliveryStatus status) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));

        delivery.setStatus(status);

        // ✅ Lifecycle timestamps
        if (status == DeliveryStatus.ASSIGNED && delivery.getAssignedAt() == null) {
            delivery.setAssignedAt(LocalDateTime.now());
        }

        if (status == DeliveryStatus.DELIVERED) {
            delivery.setDeliveredAt(LocalDateTime.now());

            // ✅ Sync order status with delivery status
            Order order = delivery.getOrder();
            if (order != null) {
                order.setStatus(OrderStatus.DELIVERED);
                orderRepository.save(delivery.getOrder()); // persist order update
            }
        }

        return deliveryRepository.save(delivery);
    }

    // ✅ Get deliveries assigned to a specific person
    public List<Delivery> getDeliveriesByPerson(Long deliveryPersonId) {
        return deliveryRepository.findByDeliveryPersonId(deliveryPersonId);
    }

    // ✅ Get delivery by order
    public Optional<Delivery> getDeliveryByOrder(Long orderId) {
        return deliveryRepository.findByOrderId(orderId);
    }
}
