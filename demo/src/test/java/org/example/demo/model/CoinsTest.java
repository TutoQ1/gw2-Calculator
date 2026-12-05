package org.example.demo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoinsTest {

    @Test
    void buildsFromGoldSilverAndCopper() {
        Coins coins = Coins.of(1, 2, 3);

        assertEquals(10_203L, coins.totalCopper());
        assertEquals("1g 2s 3c", coins.format());
        assertEquals(1L, coins.goldPart());
        assertEquals(2L, coins.silverPart());
        assertEquals(3L, coins.copperPart());
    }

    @Test
    void supportsArithmeticWithoutFloatingPointLoss() {
        Coins coins = Coins.ofTotal(333);

        assertEquals(666, coins.times(2).totalCopper());
        assertEquals(999, coins.plus(coins).plus(coins).totalCopper());
        assertEquals(1, coins.times(3).minus(Coins.ofTotal(998)).totalCopper());
    }

    @Test
    void formatsNegativeValues() {
        Coins coins = Coins.ofTotal(-10_203);

        assertTrue(coins.isNegative());
        assertEquals("-1g 2s 3c", coins.format());
    }

    @Test
    void zeroIsSingletonAndPositive() {
        assertTrue(Coins.ZERO.isZero());
        assertFalse(Coins.ZERO.isPositive());
        assertTrue(Coins.ofTotal(1).isPositive());
    }

    @Test
    void rejectsOverflow() {
        assertThrows(ArithmeticException.class,
                () -> Coins.ofTotal(Long.MAX_VALUE).plus(Coins.ofTotal(1)));
    }
}
