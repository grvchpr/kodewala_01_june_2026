package com.kodewala.thread7;

import java.util.concurrent.locks.ReentrantLock;

public class Task {
	ReentrantLock lock = new ReentrantLock();

	public void doSomething() {
		lock.lock();
		for (int i = 0; i < 10; i++) {
			System.out.println("Task do Something......[" + Thread.currentThread().getName() + "] and i: " + i);
		}
		lock.unlock();
		System.out.println();
	}
}
