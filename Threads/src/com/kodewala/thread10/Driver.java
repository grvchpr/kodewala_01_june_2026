package com.kodewala.thread10;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Driver {
	public static void main(String[] args) throws InterruptedException, ExecutionException {
		
		// cf1
		CompletableFuture<Integer> cf1 = CompletableFuture.supplyAsync(() -> 
		{
			System.out.println(Thread.currentThread().getName());
			return 20;
		}).thenApplyAsync((n) -> 
		{
			System.out.println(Thread.currentThread().getName());
			return n * 10;
		});
		
		// cf2
		CompletableFuture<Integer> cf2 = CompletableFuture.supplyAsync(() -> 
		{
			System.out.println(Thread.currentThread().getName());
			return 40;
		}).thenApplyAsync((n) -> 
		{
			System.out.println(Thread.currentThread().getName());
			return n * 10;
		});
		
		// combine the result
		CompletableFuture<Integer> finalCf = cf2.thenCombineAsync(cf1, (a, b) -> a+b);
		
		System.out.println(finalCf.get());
	}
}
