package org.example.demo.services.gw2;

import org.example.demo.model.ItemInfo;
import org.example.demo.model.ItemPrice;
import org.example.demo.model.ItemQuote;
import org.example.demo.model.ItemSummary;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Read-only access to the official Guild Wars 2 API (api.guildwars2.com/v2).
 */
public interface Gw2ApiClient {

    Optional<ItemInfo> findItem(long id) throws Gw2ApiException;

    Optional<ItemPrice> findPrice(long id) throws Gw2ApiException;

    Optional<ItemQuote> fetchQuote(long id) throws Gw2ApiException;

    /**
     * IDs of every item that currently has Trading Post data.
     */
    List<Long> fetchTradeableItemIds() throws Gw2ApiException;

    /**
     * Item summaries used to build the local name index.
     */
    List<ItemSummary> fetchItemSummaries(Collection<Long> ids) throws Gw2ApiException;
}
