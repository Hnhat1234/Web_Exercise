package app.util;

import java.security.SecureRandom;

public final class Otp {

    public static final int VALID_MINUTES = 15;

    private static final SecureRandom RANDOM = new SecureRandom();

    private Otp() {
    }

    public static String generate() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }
}
