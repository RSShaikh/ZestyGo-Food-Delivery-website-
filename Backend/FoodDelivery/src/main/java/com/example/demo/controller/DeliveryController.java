package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Delivery;
import com.example.demo.model.DeliveryDto;
import com.example.demo.model.DeliveryStatus;
import com.example.demo.repository.DeliveryRepository;
import com.example.demo.service.DeliveryService;

@RestController
@RequestMapping("/api/deliveries")
@CrossOrigin(origins = "http://localhost:3000")
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final DeliveryRepository deliveryRepository;

    public DeliveryController(DeliveryService deliveryService, DeliveryRepository deliveryRepository) {
        this.deliveryService = deliveryService;
        this.deliveryRepository = deliveryRepository;
    }

    // ✅ Get all deliveries as DTOs
    @GetMapping
    public List<DeliveryDto> getAllDeliveries() {
        return deliveryRepository.findAll().stream()
            .map(delivery -> {
                DeliveryDto dto = new DeliveryDto();
                dto.setId(delivery.getId());
                dto.setOrderId(delivery.getOrder().getId());
                dto.setDeliveryPersonId(delivery.getDeliveryPerson().getId());
                dto.setDeliveryPersonName(delivery.getDeliveryPerson().getFullName());
                dto.setStatus(delivery.getStatus().name());
                dto.setAssignedAt(delivery.getAssignedAt());
                dto.setDeliveredAt(delivery.getDeliveredAt());
                return dto;
            })
            .toList();
    }

    // ✅ Assign delivery using JSON body { "orderId": ..., "deliveryPersonId": ... }
    @PostMapping("/assign")
    public ResponseEntity<DeliveryDto> assignDelivery(@RequestBody Map<String, Long> body) {
        Long orderId = body.get("orderId");
        Long deliveryPersonId = body.get("deliveryPersonId");

        Delivery delivery = deliveryService.assignDelivery(orderId, deliveryPersonId);

        DeliveryDto dto = new DeliveryDto();
        dto.setId(delivery.getId());
        dto.setOrderId(delivery.getOrder().getId());
        dto.setDeliveryPersonId(delivery.getDeliveryPerson().getId());
        dto.setDeliveryPersonName(delivery.getDeliveryPerson().getFullName());
        dto.setStatus(delivery.getStatus().name());
        dto.setAssignedAt(delivery.getAssignedAt());
        dto.setDeliveredAt(delivery.getDeliveredAt());

        return ResponseEntity.ok(dto);
    }

    // ✅ Update delivery status (accepts JSON body { "status": "DELIVERED" })
    @PutMapping("/{id}/status")
    public ResponseEntity<DeliveryDto> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        DeliveryStatus status = DeliveryStatus.valueOf(body.get("status"));
        Delivery delivery = deliveryService.updateStatus(id, status);

        DeliveryDto dto = new DeliveryDto();
        dto.setId(delivery.getId());
        dto.setOrderId(delivery.getOrder().getId());
        dto.setDeliveryPersonId(delivery.getDeliveryPerson().getId());
        dto.setDeliveryPersonName(delivery.getDeliveryPerson().getFullName());
        dto.setStatus(delivery.getStatus().name());
        dto.setAssignedAt(delivery.getAssignedAt());
        dto.setDeliveredAt(delivery.getDeliveredAt());

        return ResponseEntity.ok(dto);
    }

    // ✅ Get deliveries assigned to a specific person
    @GetMapping("/person/{deliveryPersonId}")
    public ResponseEntity<List<DeliveryDto>> getDeliveriesByPerson(@PathVariable Long deliveryPersonId) {
        return ResponseEntity.ok(
            deliveryService.getDeliveriesByPerson(deliveryPersonId).stream()
                .map(delivery -> {
                    DeliveryDto dto = new DeliveryDto();
                    dto.setId(delivery.getId());
                    dto.setOrderId(delivery.getOrder().getId());
                    dto.setDeliveryPersonId(delivery.getDeliveryPerson().getId());
                    dto.setDeliveryPersonName(delivery.getDeliveryPerson().getFullName());
                    dto.setStatus(delivery.getStatus().name());
                    dto.setAssignedAt(delivery.getAssignedAt());
                    dto.setDeliveredAt(delivery.getDeliveredAt());
                    return dto;
                })
                .toList()
        );
    }

    // ✅ Get delivery by order, return 404 if not found
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getDeliveryByOrder(@PathVariable Long orderId) {
        return deliveryService.getDeliveryByOrder(orderId)
            .map(delivery -> {
                DeliveryDto dto = new DeliveryDto();
                dto.setId(delivery.getId());
                dto.setOrderId(delivery.getOrder().getId());
                dto.setDeliveryPersonId(delivery.getDeliveryPerson().getId());
                dto.setDeliveryPersonName(delivery.getDeliveryPerson().getFullName());
                dto.setStatus(delivery.getStatus().name());
                dto.setAssignedAt(delivery.getAssignedAt());
                dto.setDeliveredAt(delivery.getDeliveredAt());
                return dto;
            })
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
