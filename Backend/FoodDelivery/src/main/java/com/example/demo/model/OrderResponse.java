	package com.example.demo.model;
	
	import java.time.LocalDateTime;
	import java.util.List;
	
	public class OrderResponse {
	
		private Long id; 
		private LocalDateTime createdAt; 
		private CustomerDetails customerDetails; 
		private List<OrderItemDto> orderItems; 
		private Double totalAmount; 
		private String status;
		private String razorpayOrderId;
		private Long userId; 
		private String userName; 
		private String userEmail;
//		private DeliveryResponse delivery;
		private DeliveryDto delivery;
		
		
public DeliveryDto getDelivery() {
			return delivery;
		}
		public void setDelivery(DeliveryDto delivery) {
			this.delivery = delivery;
		}
		//		public DeliveryResponse getDelivery() {
//			return delivery;
//		}
//		public void setDelivery(DeliveryResponse delivery) {
//			this.delivery = delivery;
//		}
		public Long getUserId() {
			return userId;
		}
		public void setUserId(Long userId) {
			this.userId = userId;
		}
		public String getUserName() {
			return userName;
		}
		public void setUserName(String userName) {
			this.userName = userName;
		}
		public String getUserEmail() {
			return userEmail;
		}
		public void setUserEmail(String userEmail) {
			this.userEmail = userEmail;
		}
		private PaymentDto payment;
		
		public PaymentDto getPayment() {
			return payment;
		}
		public void setPayment(PaymentDto payment) {
			this.payment = payment;
		}
		public String getRazorpayOrderId() {
			return razorpayOrderId;
		}
		public void setRazorpayOrderId(String razorpayOrderId) {
			this.razorpayOrderId = razorpayOrderId;
		}
		public Long getId() {
			return id;
		}
		public void setId(Long id) {
			this.id = id;
		}
		public LocalDateTime getCreatedAt() {
			return createdAt;
		}
		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}
		public CustomerDetails getCustomerDetails() {
			return customerDetails;
		}
		public void setCustomerDetails(CustomerDetails customerDetails) {
			this.customerDetails = customerDetails;
		}
		public List<OrderItemDto> getOrderItems() {
			return orderItems;
		}
		public void setOrderItems(List<OrderItemDto> orderItems) {
			this.orderItems = orderItems;
		}
		public Double getTotalAmount() {
			return totalAmount;
		}
		public void setTotalAmount(Double totalAmount) {
			this.totalAmount = totalAmount;
		}
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		
	}
	
