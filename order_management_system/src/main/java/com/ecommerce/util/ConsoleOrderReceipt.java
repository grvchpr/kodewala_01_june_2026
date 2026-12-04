
package com.ecommerce.util;

import java.math.BigDecimal;

public final class ConsoleOrderReceipt {

    private static final int WIDTH = 62;

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32;1m";
    private static final String BLUE = "\u001B[34;1m";
    private static final String CYAN = "\u001B[36;1m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[90m";

    private ConsoleOrderReceipt() {
    }

    public static void print(
            int orderId,
            int customerId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal totalAmount,
            String status,
            int stockBefore,
            int stockAfter,
            boolean cartEmpty) {

        line('╭', '─', '╮');

        System.out.println("│ " + GREEN + "✔" + RESET
                + " " + BOLD + "Order #" + orderId
                + " — Successful" + RESET
                + spaces(WIDTH - visibleLength(
                        "✔ Order #" + orderId + " — Successful") - 2)
                + "│");

        line('├', '─', '┤');

        row("Customer ID", String.valueOf(customerId));
        row("Product", productName);
        row("Quantity ordered", String.valueOf(quantity));
        row("Unit price", formatMoney(unitPrice));

        line('├', '─', '┤');

        System.out.println("│ " + BOLD + "Order total" + RESET
                + spaces(WIDTH - 2 - "Order total".length()
                        - formatMoney(totalAmount).length())
                + GREEN + BOLD + formatMoney(totalAmount)
                + RESET + " │");

        row("Order status", BLUE + status + RESET);
        row("Stock before checkout", String.valueOf(stockBefore));
        row("Stock after checkout",
                GREEN + String.valueOf(stockAfter) + RESET);

        row("Cart after checkout",
                cartEmpty ? GREEN + "Empty" + RESET : "Not empty");

        line('╰', '─', '╯');
    }

    private static void row(String label, String value) {
        String plainValue = stripAnsi(value);

        int padding = WIDTH - 3 - label.length()
                - plainValue.length();

        if (padding < 1) {
            padding = 1;
        }

        System.out.println("│ " + label + spaces(padding)
                + value + " │");
    }

    private static void line(char left, char middle, char right) {
        System.out.print(left);
        for (int i = 0; i < WIDTH - 2; i++) {
            System.out.print(middle);
        }
        System.out.println(right);
    }

    private static String spaces(int count) {
        return " ".repeat(Math.max(0, count));
    }

    private static String formatMoney(BigDecimal amount) {
        return "₹" + amount.setScale(
                2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private static String stripAnsi(String value) {
        return value.replaceAll("\u001B\\[[;\\d]*m", "");
    }

    private static int visibleLength(String value) {
        return stripAnsi(value).length();
    }
}
