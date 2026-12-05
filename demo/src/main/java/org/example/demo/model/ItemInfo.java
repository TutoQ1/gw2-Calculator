package org.example.demo.model;

import java.util.Objects;

/**
 * Item details returned by {@code /v2/items}.
 */
public record ItemInfo(long id,
                       String name,
                       String type,
                       String rarity,
                       int level,
                       Coins vendorValue,
                       String iconUrl) {

    public ItemInfo {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(rarity, "rarity");
        Objects.requireNonNull(vendorValue, "vendorValue");
    }
}
