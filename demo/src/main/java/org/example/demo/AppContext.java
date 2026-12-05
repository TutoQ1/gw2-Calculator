package org.example.demo;

import javafx.application.HostServices;
import org.example.demo.services.ItemCatalog;
import org.example.demo.services.SaleService;
import org.example.demo.services.gw2.Gw2ApiClient;

import java.util.Objects;

/**
 * Application-wide dependencies shared by the controllers.
 */
public record AppContext(Gw2ApiClient apiClient,
                         ItemCatalog itemCatalog,
                         SaleService saleService,
                         HostServices hostServices) {

    public AppContext {
        Objects.requireNonNull(apiClient, "apiClient");
        Objects.requireNonNull(itemCatalog, "itemCatalog");
        Objects.requireNonNull(saleService, "saleService");
        Objects.requireNonNull(hostServices, "hostServices");
    }
}
