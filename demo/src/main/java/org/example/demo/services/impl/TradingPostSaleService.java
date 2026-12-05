package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.example.demo.model.SaleBreakdown;
import org.example.demo.services.SaleService;

import java.util.Objects;

/**
 * Implements the real Trading Post fees:
 * <ul>
 *     <li>5% listing fee, rounded up, minimum 1 copper.</li>
 *     <li>10% exchange fee, rounded up, minimum 1 copper.</li>
 * </ul>
 *
 * <p>The fees are calculated on the total sale value, which is how the game
 * charges them for a listing.</p>
 */
public final class TradingPostSaleService implements SaleService {

    public static final int LISTING_FEE_PERCENT = 5;
    public static final int EXCHANGE_FEE_PERCENT = 10;

    @Override
    public SaleBreakdown sale(Coins unitPrice, long quantity) {
        Objects.requireNonNull(unitPrice, "unitPrice");
        if (unitPrice.isNegative()) {
            throw new IllegalArgumentException("The unit price cannot be negative");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("The quantity must be greater than zero");
        }

        Coins gross;
        try {
            gross = unitPrice.times(quantity);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("The total amount is too large", exception);
        }
        Coins listing = listingFee(gross);
        Coins exchange = exchangeFee(gross);
        Coins net = gross.minus(listing).minus(exchange);

        return new SaleBreakdown(unitPrice, quantity, gross, listing, exchange, net);
    }

    @Override
    public Coins listingFee(Coins gross) {
        return percentageFee(gross, LISTING_FEE_PERCENT);
    }

    @Override
    public Coins exchangeFee(Coins gross) {
        return percentageFee(gross, EXCHANGE_FEE_PERCENT);
    }

    @Override
    public Coins breakEvenSellPrice(Coins cost) {
        Objects.requireNonNull(cost, "cost");
        if (cost.isNegative()) {
            throw new IllegalArgumentException("The cost cannot be negative");
        }
        if (cost.isZero()) {
            return Coins.ZERO;
        }

        long target = cost.totalCopper();
        long low = target;
        long high = Math.max(target + 1, Math.multiplyExact(target, 2));

        while (sale(Coins.ofTotal(high), 1).net().totalCopper() < target) {
            high = Math.multiplyExact(high, 2);
        }

        while (low < high) {
            long middle = low + (high - low) / 2;
            if (sale(Coins.ofTotal(middle), 1).net().totalCopper() >= target) {
                high = middle;
            } else {
                low = middle + 1;
            }
        }

        return Coins.ofTotal(low);
    }

    private Coins percentageFee(Coins gross, long percent) {
        Objects.requireNonNull(gross, "gross");
        if (gross.isNegative()) {
            throw new IllegalArgumentException("The gross amount cannot be negative");
        }
        if (gross.isZero()) {
            return Coins.ZERO;
        }

        long numerator;
        try {
            numerator = Math.multiplyExact(gross.totalCopper(), percent);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("The gross amount is too large", exception);
        }
        long fee = Math.max(1L, Math.ceilDiv(numerator, 100L));
        return Coins.ofTotal(fee);
    }
}
