package finance.oneloan;

import java.sql.SQLException;

public class Driver {

	public static void main(String[] args) throws ClassNotFoundException, SQLException {
		OrderManagement.updateOrder(102, "PAID");
		//InsertOrder.insertRecord();
		DeleteOrderHistory.deleteOrderHistory(103);
		OrderHistory.getOrderHistory();
	}

}
