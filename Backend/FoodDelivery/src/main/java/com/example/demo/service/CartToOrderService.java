package com.example.demo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.demo.model.Cart;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.User;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.MenuItemRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class CartToOrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;

    public CartToOrderService(CartRepository cartRepository,
                              OrderRepository orderRepository,
                              UserRepository userRepository,
                              MenuItemRepository menuItemRepository) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public Order checkout(Long cartId) {
        // ✅ Load cart
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        // ✅ Build order
        Order order = new Order();
        User user = userRepository.findById(cart.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        order.setUser(user);
        if (cart.getRestaurantId() == null) {
            throw new RuntimeException("Cart must include restaurant information");
        }
        order.setRestaurantId(cart.getRestaurantId());
        
        order.setStatus(OrderStatus.PENDING);

        // Map cart items → order items
        List<OrderItem> items = cart.getCartItems().stream().map(cartItem -> {
            OrderItem item = new OrderItem();
            item.setMenuItem(cartItem.getMenuItem()); // use relationship
            item.setQuantity(cartItem.getQuantity());
            item.setPrice(cartItem.getPrice());
            item.setOrder(order);
            return item;
        }).collect(Collectors.toList());

        order.setOrderItems(items);

        // Calculate total
        double total = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
        order.setTotalAmount(total);

        // Save order
        return orderRepository.save(order);
    }
}

