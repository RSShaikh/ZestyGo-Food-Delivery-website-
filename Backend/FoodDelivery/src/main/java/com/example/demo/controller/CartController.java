package com.example.demo.controller;

import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.CartItemDto;
import com.example.demo.service.CartService;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:3000")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ✅ Get cart for a user and restaurant
    @GetMapping("/{userId}/{restaurantId}")
    public ResponseEntity<Cart> getCart(@PathVariable Long userId,
                                        @PathVariable Long restaurantId) {
        return ResponseEntity.ok(cartService.getCart(userId, restaurantId));
    }

    // ✅ Merge guest cart into logged-in user's cart (after login)
//    @PostMapping("/merge")
//    public ResponseEntity<Void> mergeCart(@RequestBody List<CartItemDto> guestItems,
//    		                                  @PathVariable Long restaurantId,
//                                          Principal principal) {
//        cartService.mergeGuestCart(guestItems, principal.getName(),restaurantId); // principal.getName() = email
//        return ResponseEntity.ok().build();
//    }

    // ✅ Add item to cart
    @PostMapping("/{userId}/{restaurantId}/items")
    public ResponseEntity<Cart> addItemToCart(@PathVariable Long userId,
                                              @PathVariable Long restaurantId,
                                              @RequestBody CartItem item) {
        return ResponseEntity.ok(cartService.addItemToCart(userId, restaurantId, item));
    }

    // ✅ Remove item from cart
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<Cart> removeItemFromCart(@PathVariable Long cartItemId) {
        return ResponseEntity.ok(cartService.removeItemFromCart(cartItemId));
    }

    // ✅ Clear cart
    @DeleteMapping("/{cartId}/clear")
    public ResponseEntity<Void> clearCart(@PathVariable Long cartId) {
        cartService.clearCart(cartId);
        return ResponseEntity.noContent().build();
    }
}
