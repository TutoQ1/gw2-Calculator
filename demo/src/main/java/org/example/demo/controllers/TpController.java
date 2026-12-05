package org.example.demo.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.demo.AppContext;
import org.example.demo.controllers.ui.ViewHelper;
import org.example.demo.model.CoinParser;
import org.example.demo.model.Coins;
import org.example.demo.model.SaleBreakdown;
import org.example.demo.services.SaleService;
import org.example.demo.services.impl.TradingPostSaleService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Trading Post sale calculator.
 *
 * <p>The user enters the price of a single unit and how many units are sold.
 * The controller shows the gross amount, both real fees (5% listing and 10%
 * exchange, each rounded up with a minimum of 1 copper) and the net amount the
 * seller actually receives.</p>
 */
public class TpController implements Initializable {

    private SaleService saleService = new TradingPostSaleService();

    @FXML private Label lbl_Title;
    @FXML private Label lbl_Sub1;
    @FXML private TextField txt_Gold;
    @FXML private TextField txt_Silver;
    @FXML private TextField txt_Copper;
    @FXML private TextField txt_value;
    @FXML private Label lbl_Error;
    @FXML private Label lblGross;
    @FXML private Label lblListing;
    @FXML private Label lblExchange;
    @FXML private Label lblNet;
    @FXML private Label lblNetUnit;
    @FXML private Label lbl_Info;
    @FXML private Label added;
    @FXML private Button btn_Calc;
    @FXML private Button btn_Reset;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        lbl_Title.setText("TP@ VALUER");
        lbl_Title.setAlignment(Pos.BASELINE_CENTER);
        lbl_Sub1.setText("Enter the sell price per unit and how many units you are selling");
        lbl_Sub1.setAlignment(Pos.BASELINE_CENTER);

        txt_Gold.setPromptText("Gold");
        txt_Silver.setPromptText("Silver");
        txt_Copper.setPromptText("Copper");
        txt_value.setPromptText("units");
        lbl_Info.setText("Fees: 5% listing + 10% exchange, both rounded up with a 1 copper minimum.");

        ViewHelper.visible(false, lblGross, lblListing, lblExchange, lblNet, lblNetUnit, added);
        ViewHelper.hideError(lbl_Error);

        ViewHelper.tooltip(txt_Gold, "Gold part of the price of one unit.");
        ViewHelper.tooltip(txt_Silver, "Silver part of the price of one unit.");
        ViewHelper.tooltip(txt_Copper, "Copper part of the price of one unit.");
        ViewHelper.tooltip(txt_value, "Number of units you are selling. A full stack is 250 units.");
        ViewHelper.tooltip(btn_Calc, "Show the gross amount, fees and net profit.");
        ViewHelper.tooltip(btn_Reset, "Clear all fields and results.");
    }

    /**
     * Called by {@link MainController} so every tab shares the same services.
     */
    public void setContext(AppContext context) {
        this.saleService = context.saleService();
    }

    @FXML
    public void calculate() {
        try {
            Coins unitPrice = CoinParser.parseParts(
                    txt_Gold.getText(), txt_Silver.getText(), txt_Copper.getText());
            long quantity = parseQuantity();

            SaleBreakdown breakdown = saleService.sale(unitPrice, quantity);
            showBreakdown(breakdown);

            ViewHelper.hideError(lbl_Error);
            ViewHelper.showTemporary(added, 1);
        } catch (IllegalArgumentException exception) {
            ViewHelper.showError(lbl_Error, exception);
            ViewHelper.visible(false, lblGross, lblListing, lblExchange, lblNet, lblNetUnit);
        }
    }

    @FXML
    public void reset() {
        ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_value);
        ViewHelper.visible(false, lblGross, lblListing, lblExchange, lblNet, lblNetUnit, added);
        ViewHelper.hideError(lbl_Error);
        lbl_Info.setText("Fees: 5% listing + 10% exchange, both rounded up with a 1 copper minimum.");
    }

    private void showBreakdown(SaleBreakdown breakdown) {
        ViewHelper.setMoney(lblGross, breakdown.gross());
        ViewHelper.setMoney(lblListing, breakdown.listingFee());
        ViewHelper.setMoney(lblExchange, breakdown.exchangeFee());
        ViewHelper.setMoney(lblNet, breakdown.net());

        BigDecimal netPerUnit = BigDecimal.valueOf(breakdown.net().totalCopper())
                .divide(BigDecimal.valueOf(breakdown.quantity()), 2, RoundingMode.HALF_UP);
        lblNetUnit.setText(netPerUnit.toPlainString() + " copper");

        lbl_Info.setText("Selling " + breakdown.quantity() + " units at "
                + breakdown.unitPrice().format() + " each. Fees are charged on the gross amount.");
        ViewHelper.visible(true, lblGross, lblListing, lblExchange, lblNet, lblNetUnit);
    }

    private long parseQuantity() {
        String raw = txt_value.getText();
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Enter how many units you are selling");
        }
        try {
            long quantity = Long.parseLong(raw.trim());
            if (quantity <= 0) {
                throw new IllegalArgumentException("The quantity must be greater than zero");
            }
            return quantity;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("The quantity must be a whole number");
        }
    }
}
