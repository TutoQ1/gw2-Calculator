package org.example.demo.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.demo.controllers.ui.ViewHelper;
import org.example.demo.model.CoinParser;
import org.example.demo.model.Coins;
import org.example.demo.model.StackResult;
import org.example.demo.services.StackService;
import org.example.demo.services.impl.StackServiceImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class StackController implements Initializable {

    private final StackService stackService = new StackServiceImpl();
    private StackResult lastResult;

    @FXML private Label lbl_Title;
    @FXML private Label lbl_Sub1;
    @FXML private TextField txt_Gold;
    @FXML private TextField txt_Silver;
    @FXML private TextField txt_Copper;
    @FXML private Label lbl_Info;
    @FXML private Label lbl_Value;
    @FXML private Label lbl_Decimal;
    @FXML private Label lbl_Error;
    @FXML private TextField txt_value;
    @FXML private Label stack;
    @FXML private Label unit;
    @FXML private Label added;
    @FXML private Button btn_Mul;
    @FXML private Button btn_Result;
    @FXML private Button btn_Reset;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        lbl_Title.setText("VALUE IN STACKS");
        lbl_Title.setAlignment(Pos.BASELINE_CENTER);
        lbl_Sub1.setText("Enter the price per unit and your budget in gold");
        lbl_Sub1.setAlignment(Pos.BASELINE_CENTER);
        lbl_Info.setText("A stack contains 250 units.");
        lbl_Info.setAlignment(Pos.BASELINE_CENTER);

        txt_Gold.setPromptText("Gold");
        txt_Silver.setPromptText("Silver");
        txt_Copper.setPromptText("Copper");
        txt_value.setPromptText("Budget (gold)");

        ViewHelper.visible(false, lbl_Value, lbl_Decimal, stack, unit, added);
        ViewHelper.hideError(lbl_Error);

        ViewHelper.tooltip(txt_Gold, "Gold part of the price per unit.");
        ViewHelper.tooltip(txt_Silver, "Silver part of the price per unit.");
        ViewHelper.tooltip(txt_Copper, "Copper part of the price per unit.");
        ViewHelper.tooltip(txt_value, "Budget expressed in gold. Decimals are allowed, for example 12.5.");
        ViewHelper.tooltip(btn_Mul, "Calculate how many stacks and units fit in the budget.");
        ViewHelper.tooltip(btn_Result, "Show the last calculation.");
        ViewHelper.tooltip(btn_Reset, "Clear the fields and the result.");
    }

    @FXML
    public void handleMore() {
        try {
            Coins unitPrice = CoinParser.parseParts(
                    txt_Gold.getText(), txt_Silver.getText(), txt_Copper.getText());
            Coins budget = CoinParser.parseGold(txt_value.getText());

            lastResult = stackService.calculate(unitPrice, budget);

            ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_value);
            ViewHelper.visible(false, lbl_Value, lbl_Decimal, stack, unit);
            ViewHelper.hideError(lbl_Error);
            ViewHelper.showTemporary(added, 1);
        } catch (IllegalArgumentException exception) {
            ViewHelper.showError(lbl_Error, exception);
        }
    }

    @FXML
    public void showResult() {
        if (lastResult == null) {
            ViewHelper.showError(lbl_Error, "Calculate a value first.");
            return;
        }

        lbl_Value.setText(Long.toString(lastResult.stacks()));
        lbl_Decimal.setText(Long.toString(lastResult.units()));
        stack.setText("Stacks");
        unit.setText("Units");

        ViewHelper.visible(true, lbl_Value, lbl_Decimal, stack, unit);
        ViewHelper.hideError(lbl_Error);
        lbl_Info.setText("Stack price: " + lastResult.stackPrice().format()
                + "   |   Remaining: " + lastResult.remaining().format());
    }

    @FXML
    public void reset() {
        lastResult = null;
        ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_value);
        ViewHelper.visible(false, lbl_Value, lbl_Decimal, stack, unit);
        ViewHelper.hideError(lbl_Error);
        lbl_Info.setText("A stack contains 250 units.");
    }
}
