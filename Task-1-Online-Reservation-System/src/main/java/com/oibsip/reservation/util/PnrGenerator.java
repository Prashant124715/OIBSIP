package com.oibsip.reservation.util;

import java.util.Locale;
import java.util.UUID;

public final class PnrGenerator {

    private PnrGenerator() {
    }

    public static String generate() {
        return "PNR-" + UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
    }
}
