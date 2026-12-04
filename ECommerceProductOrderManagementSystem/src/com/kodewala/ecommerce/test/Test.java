package com.kodewala.ecommerce.test;

import java.util.Scanner;

public class Test {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		System.out.println("Enter price: ");
		double price = scanner.nextDouble();

		String formattedPrice = String.format("%.2f", price);

		System.out.println("Formatted Price: " + formattedPrice);

		System.out.println("Price: " + price);
		
		scanner.close();
	}

}
