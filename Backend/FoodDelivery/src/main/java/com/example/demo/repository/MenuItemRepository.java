package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.MenuItem;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
	
//	List<MenuItem> findByRestaurantIdAndIsAvailableTrue(Long restaurantId);
	
	List<MenuItem> findByRestaurantIdAndRestaurantIsActiveTrueAndIsAvailableTrue(Long restaurantId);

////	 ✅ New method: only menu items from active restaurants 
//	List<MenuItem> findByRestaurantIsActiveTrueAndIsAvailableTrue();
}
