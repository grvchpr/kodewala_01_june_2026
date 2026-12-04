package com.ecommerce.model;

public class Customer {
	private int customerId;
	private String customerName;
	private String email;
	private int phoneNumber;
	private String address;
	
	// Constructor
	public Customer(int customerId, String customerName, String email, int phoneNumber, String address) {
		super();
		this.customerId = customerId;
		this.customerName = customerName;
		this.email = email;
		this.phoneNumber = phoneNumber;
		this.address = address;
	}

	// Getters and Setters
	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public int getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(int phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	// toString method
	@Override
	public String toString() {
		return "\n-------------------------------------------------------------" +
				"\nCustomer Details" +
				"\n-------------------------------------------------------------" +
				"\nCustomer ID		: " + customerId +
				"\nCustomer Name	: " + customerName +
				"\nEmail			: " + email +
				"\nPhone Number		: " + phoneNumber +
				"\nAddress			: " + address +
				"\n------------------------------------------------------------";
	}
	
	
	
}
