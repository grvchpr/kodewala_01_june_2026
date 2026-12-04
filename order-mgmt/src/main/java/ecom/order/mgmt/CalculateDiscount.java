package ecom.order.mgmt;

public class CalculateDiscount {

	public int calculateDiscount(String type, int amount, int discount) {
		int finalAmount = 0;
		try {
			type=type.toUpperCase();
			switch (type) {
			case "REGULAR":
				finalAmount = amount - (amount * discount / 100);
				break;
			case "GOLD":
				finalAmount = amount - (amount * discount / 100) - 100;
				break;
			case "PLATINUM":
				finalAmount = amount - (amount * discount / 100) - 200;
				break;
			default:
				finalAmount = amount;
				break;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return finalAmount;
	}
}
