package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.MenuItem;
import com.example.demo.model.MenuItemResponse;
import com.example.demo.service.MenuItemService;

@RestController
@RequestMapping("/api/menu")
@CrossOrigin(origins = "http://localhost:3000")
public class MenuItemController {

	    private final MenuItemService menuItemService;

	    public MenuItemController(MenuItemService menuItemService) {
	        this.menuItemService = menuItemService;
	    }
	    

	    @PostMapping
	    public ResponseEntity<MenuItem> addMenuItem(@RequestBody MenuItem menuItem) {
	        return ResponseEntity.ok(menuItemService.addMenuItem(menuItem));
	    }
	    
	    //admin
	    @GetMapping 
	    public ResponseEntity<List<MenuItemResponse>> getAllMenuItems() {
	    	return ResponseEntity.ok(menuItemService.getAllMenuItems()); 
	    	}

	    @GetMapping("/{restaurantId}")
	    public ResponseEntity<List<MenuItem>> getAvailableItems(@PathVariable Long restaurantId) {
	        return ResponseEntity.ok(menuItemService.getAvailableItems(restaurantId));
	    }
	    
	 // Customer-facing: only active restaurants + available items 
//	    @GetMapping("/active") 
//	    public ResponseEntity<List<MenuItem>> getActiveMenuItems() {
//	    	return ResponseEntity.ok(menuItemService.getActiveMenuItems());
//	    	}
	    @GetMapping("/active")
	    public List<MenuItemResponse> getActiveMenu(@RequestParam Long restaurantId) {
	    	return menuItemService.getActiveMenuByRestaurant(restaurantId); 
	    	}

	    @PutMapping("/{id}")
	    public ResponseEntity<MenuItem> updateMenuItem(@PathVariable Long id, @RequestBody MenuItem updated) 
	    {
	        return ResponseEntity.ok(menuItemService.updateMenuItem(id, updated));
	    }

	    @DeleteMapping("/{id}")
	    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {
	        menuItemService.deleteMenuItem(id);
	        return ResponseEntity.noContent().build();
	    }
	}
