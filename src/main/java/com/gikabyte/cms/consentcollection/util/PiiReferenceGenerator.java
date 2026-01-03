package com.gikabyte.cms.consentcollection.util;

import java.security.SecureRandom;

public final class PiiReferenceGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PiiReferenceGenerator() {}

    /**
     * Generates a 12-digit numeric reference.
     * Safe for external sharing.
     */
    public static String generate() {
        long timePart = System.currentTimeMillis() % 1_000_000_000L; // 9 digits
        int randomPart = RANDOM.nextInt(900) + 100;                 // 3 digits

        return String.format("%09d%03d", timePart, randomPart);
    }
}
