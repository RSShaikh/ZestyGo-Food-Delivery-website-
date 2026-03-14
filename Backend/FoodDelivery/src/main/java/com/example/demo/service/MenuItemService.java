package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.model.MenuItem;
import com.example.demo.model.MenuItemResponse;
import com.example.demo.model.Restaurant;
import com.example.demo.repository.MenuItemRepository;
import com.example.demo.repository.RestaurantRepository;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuItemService(MenuItemRepository menuItemRepository,
                           RestaurantRepository restaurantRepository) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public MenuItem addMenuItem(MenuItem menuItem) {
        if (menuItem.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }

        // ✅ Resolve restaurant before saving
        Long restaurantId = menuItem.getRestaurant().getId();
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));

        menuItem.setRestaurant(restaurant);

        return menuItemRepository.save(menuItem);
    }

    //for admin
    public List<MenuItemResponse> getAllMenuItems() {
        return menuItemRepository.findAll()
        .stream()
        .map(this::toDto)
        .toList();
    }
    
 // For customer-facing views public 
//    public List<MenuItem> getActiveMenuItems() { 
//    	return menuItemRepository.findByRestaurantIsActiveTrueAndIsAvailableTrue(); 
//    	}

    
    public List<MenuItem> getAvailableItems(Long restaurantId) {
        return menuItemRepository.findByRestaurantIdAndRestaurantIsActiveTrueAndIsAvailableTrue(restaurantId);
    }
    
//    public List<MenuItem> getActiveMenuByRestaurant(Long restaurantId) { 
//    	return menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId); 
//    	}
    public List<MenuItemResponse> getActiveMenuByRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantIdAndRestaurantIsActiveTrueAndIsAvailableTrue(restaurantId)
                .stream()
                .map(this::toDto)
                .toList();
    }


    public MenuItem updateMenuItem(Long id, MenuItem updated) {
        return menuItemRepository.findById(id)
                .map(item -> {
                    item.setItemName(updated.getItemName());
                    item.setPrice(updated.getPrice());
                    item.setIsAvailable(updated.getIsAvailable());
                    item.setImageUrl(updated.getImageUrl());
                    return menuItemRepository.save(item);
                })
                .orElseThrow(() -> new RuntimeException("Menu item not found"));
    }

    public void deleteMenuItem(Long id) {
        menuItemRepository.deleteById(id);
    }
    public MenuItemResponse toDto(MenuItem item) {
        MenuItemResponse dto = new MenuItemResponse();
        dto.setId(item.getId());
        dto.setItemName(item.getItemName());
        dto.setPrice(item.getPrice());
        dto.setAvailable(item.getIsAvailable());
        dto.setImageUrl(item.getImageUrl());

        if (item.getRestaurant() != null) {
            dto.setRestaurantId(item.getRestaurant().getId());
            dto.setRestaurantName(item.getRestaurant().getName()); // ✅ map name
            dto.setRestaurantActive(item.getRestaurant().getIsActive());
        }

        return dto;
    }

    
    
}
