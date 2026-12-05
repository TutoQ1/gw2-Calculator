package org.example.demo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CoinParserTest {

    @Test
    void emptyFieldsAreTreatedAsZero() {
        assertEquals(0, CoinParser.parseParts("", null, " ").totalCopper());
    }

    @Test
    void parsesDecimalsAndCommas() {
        assertEquals(15_000, CoinParser.parseParts("1.5", "", "").totalCopper());
        assertEquals(1_250, CoinParser.parseParts("", "12,5", "").totalCopper());
    }

    @Test
    void combinesAllThreeParts() {
        assertEquals(10_203, CoinParser.parseParts("1", "2", "3").totalCopper());
    }

    @Test
    void rejectsNegativeAndInvalidAmounts() {
        assertThrows(IllegalArgumentException.class, () -> CoinParser.parseParts("-1", "", ""));
        assertThrows(IllegalArgumentException.class, () -> CoinParser.parseParts("abc", "", ""));
        assertThrows(IllegalArgumentException.class, () -> CoinParser.parseParts("0.000001", "", ""));
    }
}
