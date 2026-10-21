package org.flight.backend.common.util;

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
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(alphabet.charAt(RANDOM.nextInt(alphabet.length())));
        }
        return sb.toString();
    }
}
