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
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Restaurant;
import com.example.demo.repository.RestaurantRepository;
import com.example.demo.service.RestaurantService;

@RestController
@RequestMapping("/api/restaurants")
@CrossOrigin(origins = "http://localhost:3000")
public class RestaurantController {

	    private final RestaurantService restaurantService;

	    public RestaurantController(RestaurantService restaurantService ) {
	        this.restaurantService = restaurantService;
	    }

	    @PostMapping
	    public ResponseEntity<Restaurant> addRestaurant(@RequestBody Restaurant restaurant) {
	        return ResponseEntity.ok(restaurantService.addRestaurant(restaurant));
	    }
	    
	    @GetMapping ("/all")
	    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
	    	return ResponseEntity.ok(restaurantService.getAllRestaurants()); 
	    	}

	    @GetMapping
	    public ResponseEntity<List<Restaurant>> getActiveRestaurants() {
	        return ResponseEntity.ok(restaurantService.getActiveRestaurants());
	    }
	    
	    @GetMapping("/{id}") 
	    public ResponseEntity<Restaurant> getRestaurantById(@PathVariable Long id) { 
	    	return restaurantService.getRestaurantById(id) 
	    			.map(ResponseEntity::ok) 
	    			.orElse(ResponseEntity.notFound().build()); 
	    	}

	    @PutMapping("/{id}")
	    public ResponseEntity<Restaurant> updateRestaurant(@PathVariable Long id, @RequestBody Restaurant updated) {
	        return ResponseEntity.ok(restaurantService.updateRestaurant(id, updated));
	    }
	    
//	 // ✅ Admin: Deactivate restaurant (soft delete) 
//	    @PutMapping("/{id}/deactivate") public ResponseEntity<Void> deactivateRestaurant1(@PathVariable Long id) {
//	    	restaurantService.deactivateRestaurant(id); 
//	    	return ResponseEntity.noContent().build(); 
//	    	
//	    	} // ✅ Admin: Activate restaurant (restore)
//	    @PutMapping("/{id}/activate") public ResponseEntity<Void> activateRestaurant(@PathVariable Long id) { 
//	    	restaurantService.activateRestaurant(id);
//	    	return ResponseEntity.noContent().build();
//	    	}`

	    
//	    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
//	        restaurantService.deleteRestaurant(id);
//	        return ResponseEntity.noContent().build();
//	    }
	    @DeleteMapping("/{id}")
	    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) { 
	    	restaurantService.deleteRestaurant(id); 
	    	return ResponseEntity.noContent().build(); 
	    	}

	}

