package org.example.demo.services;

import org.example.demo.model.Coins;
import org.example.demo.model.SaleBreakdown;

/**
 * Trading Post sale math, including the real 5% listing fee and 10% exchange fee.
 */
public interface SaleService {

    SaleBreakdown sale(Coins unitPrice, long quantity);

    Coins listingFee(Coins gross);

    Coins exchangeFee(Coins gross);

    /**
     * Smallest sell price that returns at least {@code cost} copper after fees.
     */
    Coins breakEvenSellPrice(Coins cost);
}
