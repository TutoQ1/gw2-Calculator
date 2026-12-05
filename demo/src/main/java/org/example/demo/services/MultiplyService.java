package org.example.demo.services;

import org.example.demo.model.Coins;

/**
 * Accumulates multiplications of coin amounts (the "MULT" button can be pressed
 * more than once before asking for the result).
 */
public interface MultiplyService {

    void accumulate(Coins amount, long factor);

    Coins total();

    void reset();
}
