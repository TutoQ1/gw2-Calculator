package org.example.demo.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import org.example.demo.AppContext;
import org.example.demo.controllers.ui.ViewHelper;
import org.example.demo.model.Coins;
import org.example.demo.model.ItemPrice;
import org.example.demo.model.ItemQuote;
import org.example.demo.model.ItemSummary;
import org.example.demo.services.SaleService;
import org.example.demo.services.gw2.ChatLinkDecoder;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Live Trading Post price lookup.
 *
 * <p>Searches the bundled item index by name and also accepts an item ID or an
 * in-game chat link. Prices are read from the official Guild Wars 2 API and the
 * sale scenarios apply the real Trading Post fees.</p>
 */
public class TpPricesController implements Initializable {

    private static final int MAX_RESULTS = 40;

    private final ObservableList<ItemSummary> results = FXCollections.observableArrayList();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "gw2-api");
        thread.setDaemon(true);
        return thread;
    });

    private AppContext context;
    private long requestSequence;
    private ItemQuote lastQuote;

    @FXML private TextField txtSearch;
    @FXML private Button btnSearch;
    @FXML private Button btnClear;
    @FXML private ListView<ItemSummary> lstResults;
    @FXML private Label lblStatus;
    @FXML private Label lblItemName;
    @FXML private Label lblItemMeta;
    @FXML private Label lblBuy;
    @FXML private Label lblSell;
    @FXML private Label lblBuyQty;
    @FXML private Label lblSellQty;
    @FXML private TextField txtQuantity;
    @FXML private Label lblInstantNet;
    @FXML private Label lblListNet;
    @FXML private Label lblBreakEven;
    @FXML private Label lblAdvice;
    @FXML private Label lblUpdated;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        lstResults.setItems(results);
        lstResults.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(ItemSummary item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item.name() + "  (#" + item.id() + ")");
                    setTooltip(new Tooltip(
                            item.name() + "\nID: " + item.id()
                                    + "\nType: " + item.type()
                                    + "\nRarity: " + item.rarity()));
                }
            }
        });

        lstResults.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, item) -> {
                    if (item != null) {
                        loadQuote(item.id());
                    }
                });

        txtSearch.setOnAction(event -> search());
        txtQuantity.setText("1");
        txtQuantity.textProperty().addListener((observable, oldValue, newValue) -> {
            if (lastQuote != null) {
                refreshScenarios();
            }
        });

        clearDetails();
        ViewHelper.tooltip(txtSearch,
                "Item name, item ID (for example 28445) or chat link (for example [&AgEdbwAA]).");
        ViewHelper.tooltip(btnSearch, "Search the local catalog and load the live Trading Post price.");
        ViewHelper.tooltip(btnClear, "Clear the search, results and details.");
        ViewHelper.tooltip(txtQuantity, "Number of units used to calculate the sale scenarios.");
    }

    /**
     * Called by {@link MainController} with the shared application services.
     */
    public void setContext(AppContext context) {
        this.context = context;
        int size = context.itemCatalog().size();
        if (size > 0) {
            lblStatus.setText("Ready. " + size + " tradeable items available.");
        } else {
            lblStatus.setText("Ready. The local item index is missing, so search by ID or chat link.");
        }
    }

    @FXML
    public void search() {
        if (context == null) {
            return;
        }

        String query = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
        if (query.isEmpty()) {
            lblStatus.setText("Type an item name, item ID or chat link.");
            return;
        }

        OptionalLong decodedId = ChatLinkDecoder.decodeItemId(query);
        if (decodedId.isPresent()) {
            long itemId = decodedId.getAsLong();
            results.setAll(context.itemCatalog().findById(itemId).orElse(ItemSummary.placeholder(itemId)));
            lstResults.getSelectionModel().selectFirst();
            return;
        }

        List<ItemSummary> matches = context.itemCatalog().search(query, MAX_RESULTS);
        if (matches.isEmpty()) {
            results.clear();
            clearDetails();
            lblStatus.setText(context.itemCatalog().size() == 0
                    ? "No local index available. Use an item ID or chat link instead."
                    : "No items matched \"" + query + "\".");
            return;
        }

        results.setAll(matches);
        lblStatus.setText(matches.size() + " matches. Select one to load its live price.");
        lstResults.getSelectionModel().selectFirst();
    }

    @FXML
    public void clear() {
        requestSequence++;
        lastQuote = null;
        txtSearch.clear();
        txtQuantity.setText("1");
        results.clear();
        clearDetails();
        lblStatus.setText(context == null || context.itemCatalog().size() == 0
                ? "Ready."
                : "Ready. " + context.itemCatalog().size() + " tradeable items available.");
    }

    private void loadQuote(long itemId) {
        if (context == null) {
            return;
        }

        long requestId = ++requestSequence;
        lastQuote = null;

        if (context.itemCatalog().findById(itemId).isPresent()) {
            ItemSummary known = context.itemCatalog().findById(itemId).orElseThrow();
            lblItemName.setText(known.name());
            lblItemMeta.setText(metaOf(known));
        } else {
            lblItemName.setText("Item #" + itemId);
            lblItemMeta.setText("Loading item details...");
        }

        clearPriceDetails();
        lblAdvice.setText("Loading live prices...");
        lblUpdated.setText("");
        lblStatus.setText("Loading live prices for item #" + itemId + "...");

        executor.submit(() -> {
            try {
                Optional<ItemQuote> quote = context.apiClient().fetchQuote(itemId);
                Platform.runLater(() -> {
                    if (requestId != requestSequence) {
                        return;
                    }
                    if (quote.isPresent()) {
                        showQuote(quote.get());
                    } else {
                        ViewHelper.showError(lblStatus,
                                "Item #" + itemId + " was not found in the Guild Wars 2 API.");
                    }
                });
            } catch (Exception exception) {
                Platform.runLater(() -> {
                    if (requestId != requestSequence) {
                        return;
                    }
                    ViewHelper.showError(lblStatus, exception);
                });
            }
        });
    }

    private void showQuote(ItemQuote quote) {
        lastQuote = quote;

        lblItemName.setText(quote.item().name());
        lblItemMeta.setText(quote.item().type()
                + "  •  " + quote.item().rarity()
                + "  •  Vendor value: " + quote.item().vendorValue().format());

        ItemPrice price = quote.price();
        boolean hasBuy = price.hasBuyOrders();
        boolean hasSell = price.hasSellListings();

        lblBuy.setText(hasBuy ? price.buyUnitPrice().format() : "—");
        lblSell.setText(hasSell ? price.sellUnitPrice().format() : "—");
        lblBuyQty.setText(hasBuy ? Long.toString(price.buyQuantity()) : "—");
        lblSellQty.setText(hasSell ? Long.toString(price.sellQuantity()) : "—");

        refreshScenarios();

        lblUpdated.setText("Live data from api.guildwars2.com");
        lblStatus.setText("Loaded " + quote.item().name()
                + " for a quantity of " + parseQuantityOrOne() + ".");
    }

    /**
     * Recomputes the sale scenarios for the last loaded item. Called when a new
     * quote arrives and whenever the quantity field changes.
     */
    private void refreshScenarios() {
        ItemQuote quote = lastQuote;
        if (quote == null || !quote.hasPriceData()) {
            lblInstantNet.setText("—");
            lblListNet.setText("—");
            lblBreakEven.setText("—");
            lblAdvice.setText(quote == null
                    ? "Enter a name, an item ID or a chat link to begin."
                    : "This item currently has no Trading Post orders.");
            return;
        }

        ItemPrice price = quote.price();
        boolean hasBuy = price.hasBuyOrders();
        boolean hasSell = price.hasSellListings();

        SaleService saleService = context.saleService();
        long quantity = parseQuantityOrOne();
        Coins vendorTotal = quote.item().vendorValue().times(quantity);
        Coins instantNet = hasBuy ? saleService.sale(price.buyUnitPrice(), quantity).net() : Coins.ZERO;
        Coins listNet = hasSell ? saleService.sale(price.sellUnitPrice(), quantity).net() : Coins.ZERO;

        lblInstantNet.setText(hasBuy ? instantNet.format() : "—");
        lblListNet.setText(hasSell ? listNet.format() : "—");

        Coins breakEven = saleService.breakEvenSellPrice(quote.item().vendorValue());
        lblBreakEven.setText(quote.item().vendorValue().isPositive()
                ? breakEven.format() + " per unit"
                : "—");

        lblAdvice.setText(buildAdvice(quote, quantity, instantNet, listNet, vendorTotal, hasBuy, hasSell));
    }

    private static String buildAdvice(ItemQuote quote,
                                      long quantity,
                                      Coins instantNet,
                                      Coins listNet,
                                      Coins vendorTotal,
                                      boolean hasBuy,
                                      boolean hasSell) {
        List<String> lines = new ArrayList<>();
        boolean vendorWins = quote.item().vendorValue().isPositive()
                && vendorTotal.compareTo(instantNet) >= 0
                && vendorTotal.compareTo(listNet) >= 0;

        if (hasBuy) {
            lines.add("Instant sell to the highest buy order: " + instantNet.format()
                    + " net for " + quantity + " units.");
        } else {
            lines.add("No buy orders, so an instant sale is not possible.");
        }

        if (hasSell) {
            lines.add("Listing at the lowest sell price ("
                    + quote.price().sellUnitPrice().format() + "): "
                    + listNet.format() + " net.");
        } else {
            lines.add("There are no sell listings, so you set the price.");
        }

        if (quote.item().vendorValue().isPositive()) {
            lines.add("Vendor pays " + vendorTotal.format() + " for the same quantity.");
        }

        if (vendorWins) {
            lines.add("Recommendation: sell to the vendor, it beats the Trading Post after fees.");
        } else if (hasBuy && (!hasSell || instantNet.compareTo(listNet) >= 0)) {
            lines.add("Recommendation: sell instantly to the buy orders. It is the safest option.");
        } else if (hasSell) {
            lines.add("Recommendation: list at the lowest sell price and wait for a buyer.");
        } else {
            lines.add("Recommendation: list the item and set your own price.");
        }

        if (quote.item().vendorValue().isPositive()) {
            lines.add("To beat the vendor, your net per unit must be at least "
                    + quote.item().vendorValue().format() + ".");
        }

        return String.join(" ", lines);
    }

    private void clearDetails() {
        lastQuote = null;
        lblItemName.setText("Search for an item");
        lblItemMeta.setText("Prices come from the official Guild Wars 2 API.");
        lblUpdated.setText("");
        lblAdvice.setText("Enter a name, an item ID or a chat link to begin.");
        clearPriceDetails();
    }

    private void clearPriceDetails() {
        lblBuy.setText("—");
        lblSell.setText("—");
        lblBuyQty.setText("—");
        lblSellQty.setText("—");
        lblInstantNet.setText("—");
        lblListNet.setText("—");
        lblBreakEven.setText("—");
    }

    private static String metaOf(ItemSummary summary) {
        StringBuilder builder = new StringBuilder();
        if (!summary.type().isBlank()) {
            builder.append(summary.type());
        }
        if (!summary.rarity().isBlank()) {
            if (builder.length() > 0) {
                builder.append("  •  ");
            }
            builder.append(summary.rarity());
        }
        if (summary.vendorValue().isPositive()) {
            if (builder.length() > 0) {
                builder.append("  •  ");
            }
            builder.append("Vendor value: ").append(summary.vendorValue().format());
        }
        return builder.length() == 0 ? "Loading item details..." : builder.toString();
    }

    private long parseQuantityOrOne() {
        String raw = txtQuantity.getText();
        if (raw == null || raw.isBlank()) {
            return 1L;
        }
        try {
            long quantity = Long.parseLong(raw.trim());
            if (quantity <= 0) {
                return 1L;
            }
            return Math.min(quantity, 1_000_000L);
        } catch (NumberFormatException exception) {
            return 1L;
        }
    }
}
