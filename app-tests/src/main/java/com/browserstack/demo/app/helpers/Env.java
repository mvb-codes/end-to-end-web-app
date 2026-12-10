package com.browserstack.demo.app.helpers;

import java.security.SecureRandom;

/**
 * Test data comes from the environment (CI secrets / local shell). When a value is not provided,
 * random test data is generated instead.
 */
public final class Env {
    private Env() {}

    private static final SecureRandom RANDOM = new SecureRandom();

    private static String randomDigits(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) sb.append(RANDOM.nextInt(10));
        return sb.toString();
    }

    private static String suffix() {
        return Long.toString(System.currentTimeMillis(), 36) + randomDigits(3);
    }

    private static String optional(String name, java.util.function.Supplier<String> generate) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? generate.get() : v;
    }

    public static String registerName() {
        return optional("REGISTER_NAME", () -> "user" + suffix());
    }

    public static String registerEmail() {
        return optional("REGISTER_EMAIL", () -> "user" + suffix() + "@example.com");
    }

    public static String registerPassword() {
        return optional("REGISTER_PASSWORD", () -> "Pw!" + suffix());
    }

    public static String phoneNumber() {
        return optional("PHONE_NUMBER", () -> "9" + randomDigits(9));
    }

    public static String otp() {
        return optional("OTP_VALUE", () -> "1234");
    }

    /** Any 10-digit mobile number works for the standalone OTP screens. */
    public static String randomTenDigitNumber() {
        return "9" + randomDigits(9);
    }

    public static String get(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? fallback : v;
    }
}
