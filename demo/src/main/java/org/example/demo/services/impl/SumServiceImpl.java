package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.example.demo.services.SumService;

import java.util.Objects;

public final class SumServiceImpl implements SumService {

    private Coins total = Coins.ZERO;

    @Override
    public void add(Coins amount) {
        total = total.plus(Objects.requireNonNull(amount, "amount"));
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
