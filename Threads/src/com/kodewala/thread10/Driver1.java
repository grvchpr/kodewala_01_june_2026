package com.kodewala.thread10;

import java.util.concurrent.CompletableFuture;

public class Driver1 {

	public static void main(String[] args) {
		CompletableFuture<Void> future = CompletableFuture.supplyAsync(() -> "Gourav").thenAccept(name -> {
			System.out.println("name: " + name);
		});
		future.join();
	}

}
