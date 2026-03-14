package com.example.demo.service;


import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.CartItemDto;
import com.example.demo.model.MenuItem;
import com.example.demo.model.User;
import com.example.demo.repository.CartItemRepository;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.MenuItemRepository;
import com.example.demo.repository.UserRepository;

@Service
@Transactional
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
//    private final MenuItemRepository menuItemRepository;
//    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    public Cart getCart(Long userId, Long restaurantId) {
        return cartRepository.findByUserIdAndRestaurantId(userId, restaurantId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    newCart.setRestaurantId(restaurantId);
                    return cartRepository.save(newCart);
                });
    }

    public Cart addItemToCart(Long userId, Long restaurantId, CartItem item) {
        Cart cart = getCart(userId, restaurantId);
        cart.setRestaurantId(restaurantId);
        item.setCart(cart);
        cartItemRepository.save(item);
        return cartRepository.findById(cart.getId()).orElse(cart);
    }

    public Cart removeItemFromCart(Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        Cart cart = item.getCart();
        cartItemRepository.delete(item);
        return cartRepository.findById(cart.getId()).orElse(cart);
    }

    public void clearCart(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        cart.getCartItems().clear();
        cartRepository.save(cart);
    }

    public List<Cart> getAllCarts() {
        return cartRepository.findAll();
    }

//    // ✅ Merge guest cart into logged-in user's cart
//    public void mergeGuestCart(List<CartItemDto> guestItems, String email, Long restaurantId) {
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        Cart cart = cartRepository.findByUserIdAndRestaurantId(user.getId(), restaurantId)
//                .orElseGet(() -> {
//                    Cart newCart = new Cart();
//                    newCart.setUserId(user.getId());
//                    newCart.setRestaurantId(restaurantId);
//                    return cartRepository.save(newCart);
//                });
//
//        for (CartItemDto guestItem : guestItems) {
//            Optional<CartItem> existing = cart.getCartItems().stream()
//                    .filter(i -> i.getMenuItem().getId().equals(guestItem.getMenuItemId()))
//                    .findFirst();
//
//            if (existing.isPresent()) {
//                existing.get().setQuantity(existing.get().getQuantity() + guestItem.getQuantity());
//            } else {
//                MenuItem menuItem = menuItemRepository.findById(guestItem.getMenuItemId())
//                        .orElseThrow(() -> new RuntimeException("Menu item not found"));
//
//                CartItem newItem = new CartItem();
//                newItem.setMenuItem(menuItem);
//                newItem.setQuantity(guestItem.getQuantity());
//                newItem.setCart(cart);
//
//                cart.getCartItems().add(newItem);
//            }
//        }

//        cartRepository.save(cart);
//    }
}
