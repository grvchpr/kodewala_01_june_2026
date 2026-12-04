package com.kodewala.thread9.runnable;

class MyThread implements Runnable {
	int a;
	int b;

	public MyThread(int a, int b) {
		this.a = a;
		this.b = b;
	}

	@Override
	public void run() {
		int sum = a + b;
		System.out.println(sum);
	}

}

public class Driver {

	public static void main(String[] args) {
		MyThread thread= new MyThread(2, 5);
		Thread t1 = new Thread(thread);
		t1.start();
	}

}
