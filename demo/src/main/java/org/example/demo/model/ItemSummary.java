package org.example.demo.model;

import java.util.Objects;

/**
 * Lightweight item information used by the local name index and the search list.
 */
public record ItemSummary(long id, String name, String type, String rarity, Coins vendorValue) {

    public ItemSummary {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(rarity, "rarity");
        Objects.requireNonNull(vendorValue, "vendorValue");
    }

    public static ItemSummary placeholder(long id) {
        return new ItemSummary(id, "Item #" + id, "", "", Coins.ZERO);
    }
}
