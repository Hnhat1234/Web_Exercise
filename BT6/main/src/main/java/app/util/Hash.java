package app.util;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public final class Hash {

    private Hash() {
    }

    public static String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        String saltString = toHex(salt);
        return saltString + ":" + toHexString(getSHA(saltString + password));
    }

    public static boolean checkPassword(String password, String stored) {
        if (stored == null) {
            return false;
        }

        int separator = stored.indexOf(':');
        if (separator < 0) {
            return false;
        }

        String saltString = stored.substring(0, separator);
        String expected = toHexString(getSHA(saltString + password));
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                stored.substring(separator + 1).getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] getSHA(String input) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String toHexString(byte[] hash) {
        BigInteger number = new BigInteger(1, hash);
        StringBuilder hexString = new StringBuilder(number.toString(16));
        while (hexString.length() < 64) {
            hexString.insert(0, '0');
        }
        return hexString.toString();
    }

    private static String toHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            hexString.append(String.format("%02x", b));
        }
        return hexString.toString();
    }
}
