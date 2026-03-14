package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
	List<Order> findByUserId(Long userId); // fetch orders for a customer
	
	Optional<Order> findByRazorpayOrderId(String razorpayOrderId);
	
	Optional <Order> findById(Long orderId); 
	

}
