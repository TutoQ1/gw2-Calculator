package org.example.demo.services.impl;

import org.example.demo.model.Coins;
import org.example.demo.model.ItemSummary;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BundledItemCatalogTest {

    private final BundledItemCatalog catalog = new BundledItemCatalog(List.of(
            new ItemSummary(1, "Mystic Coin", "Trophy", "Rare", Coins.ofTotal(100)),
            new ItemSummary(2, "Mystic Clover", "Trophy", "Legendary", Coins.ofTotal(200)),
            new ItemSummary(3, "Coin", "Trophy", "Common", Coins.ofTotal(1)),
            new ItemSummary(4, "Copper Ore", "CraftingMaterial", "Basic", Coins.ofTotal(3))));

    @Test
    void searchesByPrefixAndRanksExactMatchesFirst() {
        List<ItemSummary> mystic = catalog.search("mystic", 10);
        assertEquals(2, mystic.size());

        List<ItemSummary> coin = catalog.search("coin", 10);
        assertEquals(3, coin.get(0).id());
        assertEquals(1, coin.get(1).id());
    }

    @Test
    void findsById() {
        Optional<ItemSummary> item = catalog.findById(2);

        assertTrue(item.isPresent());
        assertEquals("Mystic Clover", item.orElseThrow().name());
        assertTrue(catalog.findById(99).isEmpty());
    }

    @Test
    void respectsTheLimitAndIgnoresBlankQueries() {
        assertEquals(1, catalog.search("mystic", 1).size());
        assertTrue(catalog.search("  ", 10).isEmpty());
        assertTrue(catalog.search("mystic", 0).isEmpty());
    }
}
