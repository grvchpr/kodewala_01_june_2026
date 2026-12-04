package com.kodewala.thread6.itc;

public class Task {
	int data;
	boolean isDataAvailable = false;

	public synchronized void produce(int _data) throws InterruptedException {
		while (isDataAvailable) {
			System.out.println("[" + Thread.currentThread().getName() + "] is waiting");
			wait();
		}
		this.data = _data;
		System.out.println("Produce the data: " + data);
		isDataAvailable = true;
		System.out.println("Producer notifying the Consumer");
		notify();
	}

	public synchronized void consume() throws InterruptedException {
		while (!isDataAvailable) {
			System.out.println("[" + Thread.currentThread().getName() + "] is waiting");
			wait();
		}
		System.out.println("Consume the data: " + data);
		isDataAvailable = false;
		System.out.println("Producer notifying the ");
		notify();
	}
}
