package com.kodewala.thread9.callable1;

public class EmailSender {
	String email;
	String body;

	public EmailSender(String email, String body) {
		super();
		this.email = email;
		this.body = body;
	}

	public boolean sendEmail(String email, String body) {
		System.out.println("Executing sendEmail()");
		System.out.println("Sending Email to: " + email + " [" + Thread.currentThread().getName() + "]");
		try {
			Thread.currentThread().sleep(2000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return true;
	}
}
