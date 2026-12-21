package dev.rylex.gmaddons;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GmaddonsTest {
    @Test
    void modIdIsValid() {
        assertTrue(Gmaddons.MOD_ID.matches("[a-z][a-z0-9_]{1,63}"));
    }
}
