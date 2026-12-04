package com.ecommerce.model;

public class CartItem {
	private int productId;
	private String productName;
	private double price;
	private int quantity;
	private double totalPrice;

	// Constructor
	public CartItem(int productId, String productName, double price, int quantity, double totalPrice) {
		super();
		this.productId = productId;
		this.productName = productName;
		this.price = price;
		this.quantity = quantity;
		this.totalPrice = totalPrice;
	}

	// getters and setters
	public int getProductId() {
		return productId;
	}

	public void setProductId(int productId) {
		this.productId = productId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public double getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(double totalPrice) {
		this.totalPrice = totalPrice;
	}

	@Override
	public String toString() {
		return "\n-------------------------------------------------------------" +
				"\nCART ITEMS" +
				"n-------------------------------------------------------------" +
				"\nProduct ID	: " + productId +
				"\nProduct Name	: " + productName +
				"\nPrice		: ₹" + String.format("%.2f", price) +
				"\nQuantity		: " + quantity +
				"\nTotal Price	: ₹" + String.format("%.2f", totalPrice)+
				"\n-------------------------------------------------------------";
	}

}
