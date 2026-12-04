package com.kodewala.thread9.callable;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class MyThread implements Callable<Integer> {

	@Override
	public Integer call() {
		return 200;
	}
}

public class Driver {

	public static void main(String[] args) {

		ExecutorService es = Executors.newFixedThreadPool(1);

		Future<Integer> fs = es.submit(new MyThread());

		try {
			System.out.println("Result: " + fs.get());
		} catch (InterruptedException | ExecutionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		es.shutdown();

	}

}
