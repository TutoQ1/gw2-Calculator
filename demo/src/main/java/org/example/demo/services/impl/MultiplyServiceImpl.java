package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.example.demo.services.MultiplyService;

import java.util.Objects;

public final class MultiplyServiceImpl implements MultiplyService {

    private Coins total = Coins.ZERO;

    @Override
    public void accumulate(Coins amount, long factor) {
        Objects.requireNonNull(amount, "amount");
        if (factor < 0) {
            throw new IllegalArgumentException("The multiplier cannot be negative");
        }
        total = total.plus(amount.times(factor));
    }

    @Override
    public Coins total() {
        return total;
    }

    @Override
    public void reset() {
        total = Coins.ZERO;
    }
}
