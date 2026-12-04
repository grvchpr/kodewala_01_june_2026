package com.kodewala.thread9.callable1;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class Task implements Callable<Boolean> {
	EmailSender emailSender;

	public Task(EmailSender emailSender) {
		super();
		this.emailSender = emailSender;
	}

	@Override
	public Boolean call() throws Exception {
		System.out.println("Executing call()");
		return emailSender.sendEmail(emailSender.email, emailSender.body);
	}

}

public class Driver {

	public static void main(String[] args) {
		System.out.println("Main() Start");
		ExecutorService fixedThreadPool = Executors.newFixedThreadPool(5);
		for (int i = 0; i < 10; i++) {
			EmailSender emailSender = new EmailSender("gouravc@thisgourav.me_" + i, "This is email body");
			Task task = new Task(emailSender);
			Future<Boolean> submit = fixedThreadPool.submit(task);
			try {
				submit.get();
			} catch (InterruptedException | ExecutionException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		System.out.println("Main() End");
	}
}