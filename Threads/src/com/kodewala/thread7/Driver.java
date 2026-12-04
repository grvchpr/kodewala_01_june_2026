package com.kodewala.thread7;

class MyThread extends Thread {
	Task task;

	public MyThread(Task task) {
		this.task = task;
	}

	@Override
	public void run() {
		task.doSomething();
	}
}

public class Driver {

	public static void main(String[] args) {
		Task task = new Task();
		MyThread t1 = new MyThread(task);
		t1.setName("T1");
		t1.start();
		
		MyThread t2 = new MyThread(task);
		t2.setName("T2");
		t2.start();
	}

}
