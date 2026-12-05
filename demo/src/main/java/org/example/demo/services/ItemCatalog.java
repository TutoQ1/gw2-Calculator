package org.example.demo.services;

import org.example.demo.model.ItemSummary;

import java.util.List;
import java.util.Optional;

/**
 * Local item catalog used to search items by name without downloading the full
 * catalog on every launch.
 */
public interface ItemCatalog {

    List<ItemSummary> search(String query, int limit);

    Optional<ItemSummary> findById(long id);

    int size();
}
