package ecom.order.mgmt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class CalculateDiscountTests {
	@Test
	public void testCalculateDiscountForRegular() {
		int expected = 900;
		CalculateDiscount discount = new CalculateDiscount();
		int actual = discount.calculateDiscount("REGULAR", 1000, 10);

		assertEquals(expected, actual);
	}

	@Test
	public void testCalculateDiscountForGold() {
		int expected = 800;
		CalculateDiscount discount = new CalculateDiscount();
		int actual = discount.calculateDiscount("GOLD", 1000, 10);

		assertEquals(expected, actual);
	}

	@Test
	public void testCalculateDiscountInvalidType() {
		int expected = 1000;
		CalculateDiscount discount = new CalculateDiscount();
		int actual = discount.calculateDiscount("Premium", 1000, 10);

		assertEquals(expected, actual);
	}

	@Test
	void testCalculateDiscountNullType() {
		int expected = 1000;
		CalculateDiscount discount = new CalculateDiscount();
		int actual = discount.calculateDiscount(null, 1000, 10);

		assertEquals(expected, actual);
	}
}
