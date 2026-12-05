package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.example.demo.model.SaleBreakdown;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TradingPostSaleServiceTest {

    private final TradingPostSaleService service = new TradingPostSaleService();

    @Test
    void chargesFivePercentListingAndTenPercentExchange() {
        SaleBreakdown sale = service.sale(Coins.ofTotal(5), 250);

        assertEquals(1_250, sale.gross().totalCopper());
        assertEquals(63, sale.listingFee().totalCopper());
        assertEquals(125, sale.exchangeFee().totalCopper());
        assertEquals(1_062, sale.net().totalCopper());
    }

    @Test
    void roundsFeesUp() {
        assertEquals(1, service.listingFee(Coins.ofTotal(1)).totalCopper());
        assertEquals(1, service.exchangeFee(Coins.ofTotal(1)).totalCopper());
        assertEquals(6, service.listingFee(Coins.ofTotal(101)).totalCopper());
        assertEquals(11, service.exchangeFee(Coins.ofTotal(101)).totalCopper());
    }

    @Test
    void feesHaveAMinimumOfOneCopper() {
        assertEquals(1, service.listingFee(Coins.ofTotal(1)).totalCopper());
        assertEquals(1, service.exchangeFee(Coins.ofTotal(1)).totalCopper());
        assertEquals(0, service.listingFee(Coins.ZERO).totalCopper());
        assertEquals(0, service.exchangeFee(Coins.ZERO).totalCopper());
    }

    @Test
    void breakEvenPriceCoversTheCost() {
        Coins price = service.breakEvenSellPrice(Coins.ofTotal(1_000));

        assertEquals(1_177, price.totalCopper());
        assertEquals(1_000, service.sale(price, 1).net().totalCopper());
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> service.sale(Coins.ofTotal(1), 0));
        assertThrows(IllegalArgumentException.class, () -> service.sale(Coins.ofTotal(-1), 1));
        assertThrows(IllegalArgumentException.class, () -> service.breakEvenSellPrice(Coins.ofTotal(-1)));
    }
}
