package org.flight.backend.util;

import java.security.SecureRandom;

/**
 * Generates airline style reference codes.
 */
public final class ReferenceGenerator {

    /** Record locators avoid characters that are easily confused when read aloud (0/O, 1/I). */
    private static final String PNR_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private ReferenceGenerator() {
    }

    public static String recordLocator() {
        return randomString(PNR_ALPHABET, 6);
    }

    public static String digits(int length) {
        return randomString("0123456789", length);
    }

    public static String alphanumeric(int length) {
        return randomString("ABCDEFGHJKLMNPQRSTUVWXYZ0123456789", length);
    }

    private static String randomString(String alphabet, int length) {
        StringBuilder result = new StringBuilder(length);
        for (int position = 0; position < length; position++) {
            int randomIndex = RANDOM.nextInt(alphabet.length());
            result.append(alphabet.charAt(randomIndex));
        }
        return result.toString();
    }
}
