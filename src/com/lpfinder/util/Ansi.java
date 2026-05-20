package com.lpfinder.util;

public final class Ansi {
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[97m";
    private static final String BOLD = "\u001B[1m";

    private Ansi() {
    }

    public static String banner(String value) {
        return BOLD + CYAN + "=== " + value + " ===" + RESET;
    }

    public static String info(String value) {
        return BLUE + value + RESET;
    }

    public static String success(String value) {
        return GREEN + value + RESET;
    }

    public static String warning(String value) {
        return YELLOW + value + RESET;
    }

    public static String error(String value) {
        return RED + value + RESET;
    }

    public static String highlight(String value) {
        return WHITE + BOLD + value + RESET;
    }

    public static String muted(String value) {
        return CYAN + value + RESET;
    }
}
