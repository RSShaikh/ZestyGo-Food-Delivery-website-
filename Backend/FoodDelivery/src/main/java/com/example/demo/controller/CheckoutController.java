package com.example.demo.controller;

import com.example.demo.model.Order;
import com.example.demo.service.CartToOrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {
    private final CartToOrderService cartToOrderService;

    public CheckoutController(CartToOrderService cartToOrderService) {
        this.cartToOrderService = cartToOrderService;
    }

    // Checkout: convert cart → order
    @PostMapping("/{cartId}")
    public Order checkout(@PathVariable Long cartId) {
        return cartToOrderService.checkout(cartId);
    }
}
