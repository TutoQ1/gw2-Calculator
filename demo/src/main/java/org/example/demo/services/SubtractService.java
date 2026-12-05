package org.example.demo.services;

import org.example.demo.model.Coins;

/**
 * Subtracts one coin amount from another.
 */
public interface SubtractService {

    /**
     * @throws IllegalArgumentException when {@code subtrahend} is greater than
     *                                  {@code minuend} (the game currency cannot be negative).
     */
    Coins subtract(Coins minuend, Coins subtrahend);
}
