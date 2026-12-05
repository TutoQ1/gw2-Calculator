package org.example.demo.services;

import org.example.demo.model.Coins;

/**
 * Accumulates several coin amounts (the "SUM" button can be pressed more than once).
 */
public interface SumService {

    void add(Coins amount);

    Coins total();

    void reset();
}
