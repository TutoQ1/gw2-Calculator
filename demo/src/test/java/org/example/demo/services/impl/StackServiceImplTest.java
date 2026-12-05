package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.example.demo.model.StackResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StackServiceImplTest {

    private final StackServiceImpl service = new StackServiceImpl();

    @Test
    void convertsBudgetIntoStacksAndUnits() {
        StackResult result = service.calculate(Coins.of(0, 2, 0), Coins.of(12, 0, 0));

        assertEquals(2, result.stacks());
        assertEquals(100, result.units());
        assertEquals(Coins.of(5, 0, 0), result.stackPrice());
        assertEquals(0, result.remaining().totalCopper());
    }

    @Test
    void keepsTheLeftoverCopper() {
        StackResult result = service.calculate(Coins.of(0, 2, 0), Coins.of(12, 0, 3));

        assertEquals(2, result.stacks());
        assertEquals(100, result.units());
        assertEquals(3, result.remaining().totalCopper());
    }

    @Test
    void rejectsNonPositivePriceAndNegativeBudget() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculate(Coins.ZERO, Coins.ofTotal(100)));
        assertThrows(IllegalArgumentException.class,
                () -> service.calculate(Coins.ofTotal(1), Coins.ofTotal(-1)));
    }
}
