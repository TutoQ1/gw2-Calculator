package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SubtractServiceImplTest {

    private final SubtractServiceImpl service = new SubtractServiceImpl();

    @Test
    void subtractsAmounts() {
        assertEquals(Coins.of(3, 0, 0),
                service.subtract(Coins.of(5, 0, 0), Coins.of(2, 0, 0)));
    }

    @Test
    void rejectsNegativeResults() {
        assertThrows(IllegalArgumentException.class,
                () -> service.subtract(Coins.of(1, 0, 0), Coins.of(2, 0, 0)));
    }
}
