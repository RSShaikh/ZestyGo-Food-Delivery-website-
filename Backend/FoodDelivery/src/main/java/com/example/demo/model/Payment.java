package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Razorpay payment ID
    @Column(name = "payment_id", unique = true)
    private String paymentId;

    // Razorpay order ID (foreign key to your Order entity)
    @Column(name = "razorpay_order_id")
    private String razorpayOrderId;

    // Signature returned by Razorpay
    @Column(name = "signature")
    private String signature;

    // Payment status: PENDING, SUCCESS, FAILED
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
    
    private String method; // card / upi / wallet 
    private String bank; // optional (if card/UPI) 
    private String wallet;

    // Amount paid
    private Double amount;

    // Timestamp
    private LocalDateTime createdAt;
    
    @OneToOne
    @JoinColumn(name = "order_id",nullable = false) 
    private Order order;

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	public String getBank() {
		return bank;
	}

	public void setBank(String bank) {
		this.bank = bank;
	}

	public String getWallet() {
		return wallet;
	}

	public void setWallet(String wallet) {
		this.wallet = wallet;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}

	public String getRazorpayOrderId() {
		return razorpayOrderId;
	}

	public void setRazorpayOrderId(String razorpayOrderId) {
		this.razorpayOrderId = razorpayOrderId;
	}

	public String getSignature() {
		return signature;
	}

	public void setSignature(String signature) {
		this.signature = signature;
	}

	public PaymentStatus getStatus() {
		return status;
	}

	public void setStatus(PaymentStatus status) {
		this.status = status;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public Order getOrder() {
		return order;
	}

	public void setOrder(Order order) {
		this.order = order;
	}

	public Payment(Long id, String paymentId, String razorpayOrderId, String signature, PaymentStatus status,
			Double amount, LocalDateTime createdAt, Order order) {
		super();
		this.id = id;
		this.paymentId = paymentId;
		this.razorpayOrderId = razorpayOrderId;
		this.signature = signature;
		this.status = status;
		this.amount = amount;
		this.createdAt = createdAt;
		this.order = order;
	}
	public Payment() { 
	 
	}

    
    
}

