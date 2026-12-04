package finance.transactionmanagement;

import finance.transactionmanagement.transaction.Transaction;

public class Driver {
	public static void main(String[] args) {
		Transaction.doTxn("20215341086", "20215341085", 2500);
	}
}
