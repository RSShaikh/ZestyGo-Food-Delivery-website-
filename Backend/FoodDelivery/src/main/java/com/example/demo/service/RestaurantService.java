package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.model.Restaurant;
import com.example.demo.repository.RestaurantRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class RestaurantService {


	    private final RestaurantRepository restaurantRepository;

	    public RestaurantService(RestaurantRepository restaurantRepository) {
	        this.restaurantRepository = restaurantRepository;
	    }

	    public Restaurant addRestaurant(Restaurant restaurant) {
	        return restaurantRepository.save(restaurant);
	    }

	    public List<Restaurant> getActiveRestaurants() {
	        return restaurantRepository.findByIsActiveTrue();
	    }
	    
	    public Optional<Restaurant> getRestaurantById(Long id) {
	    	return restaurantRepository.findById(id); 
	    	}

	    public List<Restaurant> getAllRestaurants() {
	        return restaurantRepository.findAll(); // ✅ fetch everything
	    }

	    public Restaurant updateRestaurant(Long id, Restaurant updated) {
	        return restaurantRepository.findById(id)
	                .map(r -> {
	                    r.setName(updated.getName());
	                    r.setAddress(updated.getAddress());
	                    r.setRating(updated.getRating());
	                    r.setActive(updated.getIsActive());
	                    r.setImageUrl(updated.getImageUrl());
	                    return restaurantRepository.save(r);
	                })
	                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
	    }

//	    public void deactivateRestaurant(Long id) {
//	        restaurantRepository.findById(id).ifPresent(r -> {
//	            r.setActive(false);
//	            if (r.getMenuItems() != null) {
//	                r.getMenuItems().forEach(item -> item.setIsAvailable(false));
//	            }
//	            restaurantRepository.saveAndFlush(r); // ✅ persist
//	        });
//	    }

//	    public void activateRestaurant(Long id) {
//	        restaurantRepository.findById(id).ifPresent(r -> {
//	            r.setActive(true);
//	            if (r.getMenuItems() != null) {
//	                r.getMenuItems().forEach(item -> item.setIsAvailable(true));
//	            }
//	            restaurantRepository.saveAndFlush(r); // ✅ persist
//	        });
//	    }
	    
//	    public void deleteRestaurant(Long id) {
//	        restaurantRepository.deleteById(id);
//	    }
	    public void deleteRestaurant(Long id) {
	        Restaurant restaurant = restaurantRepository.findById(id)
	            .orElseThrow(() -> new IllegalArgumentException("Restaurant not found with id: " + id));

	        // Explicitly clear menu items to avoid FK constraint issues
	        if (restaurant.getMenuItems() != null) {
	            restaurant.getMenuItems().clear();
	        }

	        restaurantRepository.delete(restaurant);
	    }

//	    public void deleteRestaurant(Long id) {
//	        Restaurant restaurant = restaurantRepository.findById(id)
//	            .orElseThrow(() -> new IllegalArgumentException("Restaurant not found with id: " + id));
//
//	        restaurantRepository.deleteById(restaurant);
//	    }


	}

