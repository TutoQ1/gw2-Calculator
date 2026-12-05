package org.example.demo.model;

import java.util.Objects;

/**
 * Current Trading Post prices for one item.
 *
 * <p>{@code buyUnitPrice} is the highest buy order (what you receive when selling
 * instantly). {@code sellUnitPrice} is the lowest sell listing (what you pay when
 * buying instantly). Both values are expressed in copper.</p>
 */
public record ItemPrice(long itemId,
                        Coins buyUnitPrice,
                        long buyQuantity,
                        Coins sellUnitPrice,
                        long sellQuantity,
                        boolean whitelisted) {

    public ItemPrice {
        Objects.requireNonNull(buyUnitPrice, "buyUnitPrice");
        Objects.requireNonNull(sellUnitPrice, "sellUnitPrice");
    }

    public static ItemPrice none(long itemId) {
        return new ItemPrice(itemId, Coins.ZERO, 0, Coins.ZERO, 0, false);
    }

    public boolean hasBuyOrders() {
        return buyQuantity > 0 && buyUnitPrice.isPositive();
    }

    public boolean hasSellListings() {
        return sellQuantity > 0 && sellUnitPrice.isPositive();
    }
}
