package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.example.demo.services.SubtractService;

import java.util.Objects;

public final class SubtractServiceImpl implements SubtractService {

    @Override
    public Coins subtract(Coins minuend, Coins subtrahend) {
        Objects.requireNonNull(minuend, "minuend");
        Objects.requireNonNull(subtrahend, "subtrahend");

        if (subtrahend.compareTo(minuend) > 0) {
            throw new IllegalArgumentException("The second amount cannot be greater than the first one");
        }

        return minuend.minus(subtrahend);
    }
}
