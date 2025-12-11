package com.crypto_flip.core.util;


import com.crypto_flip.transaction.enums.TransactionCategory;
import com.crypto_flip.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class NumberUtils {

    public static String generateNumericOTP() {
        Random random = new Random();
        int otpLength = 6;
        StringBuilder otpBuilder = new StringBuilder();

        for (int i = 0; i < otpLength; i++) {
            int digit = random.nextInt(10);
            otpBuilder.append(digit);
        }

        return otpBuilder.toString();
    }


    public static String generateAccountNumber() {
        Random random = new Random();
        long number = 1_000_000_000L + (long)(random.nextDouble() * 9_000_000_000L);
        return String.valueOf(number);
    }

    public static String normalizePhoneNumber(String phoneNumber) {
        phoneNumber = phoneNumber.replaceAll("\\s+", "");
        if (phoneNumber.startsWith("0")) {
            // Convert to +234 format
            return "+234" + phoneNumber.substring(1);
        }
        return phoneNumber;
    }


    public static BigDecimal safeConvert(String value) {
        try {
            return new BigDecimal(value);
        }catch (NumberFormatException | NullPointerException e) {
            return BigDecimal.ZERO;
        }
    }




    // --- Transaction Reference Generation ---

    /** Timestamp formatter down to milliseconds */
    private static final DateTimeFormatter TRANSACTION_TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    /** Last recorded millisecond */
    private static final AtomicLong LAST_TIMESTAMP = new AtomicLong(-1L);
    /** Sequence counter within the same millisecond */
    private static final AtomicLong SEQUENCE = new AtomicLong(0L);

    /**
     * Generates a unique, self-descriptive transaction reference:
     *  - 2-letter type code (CR/DR)
     *  - 2-letter category code (e.g., BG, SG, BC, SC, AT, FW, WW, DA, CT)
     *  - Timestamp down to milliseconds
     *  - 3-digit sequence counter to avoid collisions within the same millisecond
     *  Format: TYPE-CAT-yyyyMMddHHmmssSSS-XXX
     */
    public static String generateTransactionReference(TransactionType type,
                                                      TransactionCategory category) {
        if (type == null || category == null) {
            throw new IllegalArgumentException("type and category are required");
        }

        // Type code: CR or DR
        String typeCode = (type == TransactionType.Credit) ? "CR" : "DR";

        // Category code: two letters (first letters of first two words, or first two letters of single word)
        String[] parts = category.name().split("_");
        String catCode;
        if (parts.length >= 2) {
            catCode = ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
        } else {
            String p = parts[0];
            catCode = p.length() >= 2
                    ? p.substring(0, 2).toUpperCase(Locale.ROOT)
                    : p.toUpperCase(Locale.ROOT);
        }

        // Timestamp
        String timestamp = LocalDateTime.now().format(TRANSACTION_TIMESTAMP_FORMATTER);

        // Sequence for same-millisecond uniqueness
        long seq = nextSequence();
        String seqStr = String.format("%03d", seq);

        // Assemble reference
        return String.join("-", typeCode, catCode, timestamp, seqStr);
    }

    /**
     * Thread-safe helper: returns an incrementing sequence number (0–999) per millisecond,
     * resetting to 0 when the millisecond changes. If more than 999 calls occur within
     * a single millisecond, this will busy-wait for the next millisecond.
     */
    private static synchronized long nextSequence() {
        long now = System.currentTimeMillis();
        if (LAST_TIMESTAMP.get() != now) {
            LAST_TIMESTAMP.set(now);
            SEQUENCE.set(0L);
            return 0L;
        }

        long seq = SEQUENCE.incrementAndGet();
        if (seq > 999) {
            // Busy-wait until the millisecond advances
            do {
                now = System.currentTimeMillis();
            } while (now == LAST_TIMESTAMP.get());
            LAST_TIMESTAMP.set(now);
            SEQUENCE.set(0L);
            return 0L;
        }
        return seq;
    }
}
