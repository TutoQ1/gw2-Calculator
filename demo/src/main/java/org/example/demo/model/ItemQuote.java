package org.example.demo.model;

import java.util.Objects;

/**
 * Item details plus its current Trading Post prices.
 */
public record ItemQuote(ItemInfo item, ItemPrice price) {

    public ItemQuote {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(price, "price");
    }

    public boolean hasPriceData() {
        return price.hasBuyOrders() || price.hasSellListings();
    }
}
