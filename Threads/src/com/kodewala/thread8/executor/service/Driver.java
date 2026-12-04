package com.kodewala.thread8.executor.service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class MyThread extends Thread {
	int threadId;

	public MyThread(int threadId) {
		this.threadId = threadId;
	}

	public void run() {
		System.out.println("MyThread.run() threadId: " + threadId + " [" + Thread.currentThread().getName() + "]");
	}
}

public class Driver {

	public static void main(String[] args) {
		ExecutorService service = Executors.newFixedThreadPool(5);

		for (int i = 0; i < 10; i++) {
			MyThread task = new MyThread(i);
			service.execute(task);
		}
		service.shutdown();
	}

}