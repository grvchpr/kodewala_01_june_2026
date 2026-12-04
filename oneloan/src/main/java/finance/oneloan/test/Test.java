package finance.oneloan.test;

public class Test {
	public static void main(String[] args) {
		String state = "Tamil Nadu";

		if (state.endsWith("Naduu"))
			System.out.println("Chennai");
		else if (state.startsWith("Tamil"))
			System.out.println("Madurai");
		else
			System.out.println("Coimbatore");
	}
}
