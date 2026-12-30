package com.oibsip.reservation.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PnrGeneratorTest {

    @Test
    void generatesUniqueTextPnrsWithExpectedPrefix() {
        Set<String> pnrs = new HashSet<>();

        for (int index = 0; index < 1_000; index++) {
            String pnr = PnrGenerator.generate();
            assertTrue(pnr.startsWith("PNR-"));
            assertEquals(40, pnr.length());
            assertTrue(pnrs.add(pnr));
        }

        assertEquals(1_000, pnrs.size());
    }
}
