package org.example.demo.model;

import java.util.Objects;

/**
 * Result of buying as many whole stacks and units as a budget allows.
 */
public record StackResult(long stacks,
                          long units,
                          Coins stackPrice,
                          Coins budget,
                          Coins remaining) {

    public StackResult {
        Objects.requireNonNull(stackPrice, "stackPrice");
        Objects.requireNonNull(budget, "budget");
        Objects.requireNonNull(remaining, "remaining");
        if (stacks < 0 || units < 0) {
            throw new IllegalArgumentException("Stacks and units cannot be negative");
        }
    }
}
