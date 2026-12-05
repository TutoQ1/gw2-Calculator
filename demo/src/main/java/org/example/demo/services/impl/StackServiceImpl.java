package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.example.demo.model.StackResult;
import org.example.demo.services.StackService;

import java.util.Objects;

public final class StackServiceImpl implements StackService {

    public static final int UNITS_PER_STACK = 250;

    @Override
    public StackResult calculate(Coins unitPrice, Coins budget) {
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(budget, "budget");

        if (!unitPrice.isPositive()) {
            throw new IllegalArgumentException("The unit price must be greater than zero");
        }
        if (budget.isNegative()) {
            throw new IllegalArgumentException("The budget cannot be negative");
        }

        Coins stackPrice = unitPrice.times(UNITS_PER_STACK);
        long budgetCopper = budget.totalCopper();
        long stackPriceCopper = stackPrice.totalCopper();

        long stacks = budgetCopper / stackPriceCopper;
        long remainder = budgetCopper % stackPriceCopper;
        long units = remainder / unitPrice.totalCopper();
        long leftover = remainder % unitPrice.totalCopper();

        return new StackResult(stacks, units, stackPrice, budget, Coins.ofTotal(leftover));
    }
}
