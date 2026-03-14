package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Delivery;

public interface DeliveryRepository extends JpaRepository<Delivery,Long>{
	
	List<Delivery> findByDeliveryPersonId(Long deliveryPersonId);
	Optional<Delivery> findByOrderId(Long orderId);

}
