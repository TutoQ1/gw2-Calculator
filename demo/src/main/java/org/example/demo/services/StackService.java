package org.example.demo.services;

import org.example.demo.model.Coins;
import org.example.demo.model.StackResult;

/**
 * Converts a budget into whole stacks (250 units) and extra units.
 */
public interface StackService {

    StackResult calculate(Coins unitPrice, Coins budget);
}
