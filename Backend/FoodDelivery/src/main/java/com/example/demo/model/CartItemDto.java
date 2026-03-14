	package com.example.demo.model;
	
	public class CartItemDto {
		    private Long menuItemId;
		    private int quantity;
		    private Long restaurantId;
		    private double price;
			public double getPrice() {
				return price;
			}
			public void setPrice(double price) {
				this.price = price;
			}
			public Long getMenuItemId() {
				return menuItemId;
			}
			public Long getRestaurantId() {
				return restaurantId;
			}
			public void setRestaurantId(Long restaurantId) {
				this.restaurantId = restaurantId;
			}
			public void setMenuItemId(Long menuItemId) {
				this.menuItemId = menuItemId;
			}
			public int getQuantity() {
				return quantity;
			}
			public void setQuantity(int quantity) {
				this.quantity = quantity;
			}
	}
