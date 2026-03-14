package com.example.demo.model;

import java.time.LocalDateTime;

public class DeliveryDto {
    private Long id;
    private Long orderId;
    private String deliveryPersonName;
    private String status;
    private Long deliveryPersonId;
    private LocalDateTime assignedAt;
    private LocalDateTime deliveredAt;

    // ✅ no-args constructor
    public DeliveryDto() {}

    // ✅ convenience constructor
    public DeliveryDto(Long id, Long orderId, String deliveryPersonName, String status,
                       Long deliveryPersonId, LocalDateTime assignedAt, LocalDateTime deliveredAt) {
        this.id = id;
        this.orderId = orderId;
        this.deliveryPersonName = deliveryPersonName;
        this.status = status;
        this.deliveryPersonId = deliveryPersonId;
        this.assignedAt = assignedAt;
        this.deliveredAt = deliveredAt;
    }

    // ✅ getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getDeliveryPersonName() { return deliveryPersonName; }
    public void setDeliveryPersonName(String deliveryPersonName) { this.deliveryPersonName = deliveryPersonName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getDeliveryPersonId() { return deliveryPersonId; }
    public void setDeliveryPersonId(Long deliveryPersonId) { this.deliveryPersonId = deliveryPersonId; }

    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }

    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
}
