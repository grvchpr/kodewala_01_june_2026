
package com.ecommerce.util;

import java.util.Map;

public final class ConsoleUI {

    private static final int WIDTH = 64;

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32;1m";
    private static final String RED = "\u001B[31;1m";
    private static final String BLUE = "\u001B[34;1m";
    private static final String CYAN = "\u001B[36;1m";
    private static final String BOLD = "\u001B[1m";

    private ConsoleUI() {
    }

    public static void header(String title) {
        line('╭', '─', '╮');
        row(GREEN + "✔ " + RESET + BOLD + title + RESET);
        line('├', '─', '┤');
    }

    public static void success(String message) {
        row(GREEN + "✔ " + message + RESET);
        line('╰', '─', '╯');
    }

    public static void error(String message) {
        row(RED + "✘ " + message + RESET);
        line('╰', '─', '╯');
    }

    public static void info(String message) {
        row(CYAN + message + RESET);
    }

    public static void section(String title) {
        line('├', '─', '┤');
        row(BOLD + title + RESET);
        line('├', '─', '┤');
    }

    public static void field(String label, Object value) {
        String text = value == null ? "-" : value.toString();

        int available = WIDTH - 4 - label.length() - text.length();
        if (available < 1) {
            available = 1;
        }

        row(label + " ".repeat(available) + text);
    }

    public static void details(String title, Map<String, ?> fields) {
        header(title);

        for (Map.Entry<String, ?> entry : fields.entrySet()) {
            field(entry.getKey(), entry.getValue());
        }

        line('╰', '─', '╯');
    }

    public static void menu(String title, String... options) {
        header(title);

        for (String option : options) {
            row(option);
        }

        line('╰', '─', '╯');
    }

    private static void row(String text) {
        String visible = text.replaceAll("\u001B\\[[;\\d]*m", "");
        int padding = Math.max(1, WIDTH - visible.length() - 3);

        System.out.println("│ " + text + " ".repeat(padding) + "│");
    }

    private static void line(char left, char middle, char right) {
        System.out.print(left);

        for (int i = 0; i < WIDTH - 2; i++) {
            System.out.print(middle);
        }

        System.out.println(right);
    }
}
