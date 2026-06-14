package com.fishery.common.util;

public class IdempotentKeyGenerator {

    public static String generateKey(String... parts) {
        return String.join(":", parts);
    }

    public static String generatePortReturnKey(Long vesselId, String returnDate) {
        return generateKey("port-return", String.valueOf(vesselId), returnDate);
    }

    public static String generateCatchRecordKey(Long voyageId, String fishType, Double weight) {
        return generateKey("catch-record", String.valueOf(voyageId), fishType, String.valueOf(weight));
    }
}
