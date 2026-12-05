package org.example.demo.services.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ensures the compressed item index is actually packaged with the application.
 */
class BundledItemCatalogResourceTest {

    @Test
    void loadsTheBundledIndex() {
        BundledItemCatalog catalog = new BundledItemCatalog();

        assertTrue(catalog.size() > 20_000,
                "The bundled item index is missing or incomplete");
        assertEquals(19_721L, catalog.search("Glob of Ectoplasm", 1).get(0).id());
    }
}
