package org.example.demo.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import org.example.demo.controllers.ui.ViewHelper;
import org.example.demo.model.CoinParser;
import org.example.demo.model.Coins;
import org.example.demo.services.MultiplyService;
import org.example.demo.services.impl.MultiplyServiceImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class MultiController implements Initializable {

    private final MultiplyService multiplyService = new MultiplyServiceImpl();

    @FXML private Label lbl_Title;
    @FXML private Label lbl_Sub1;
    @FXML private TextField txt_Gold;
    @FXML private TextField txt_Silver;
    @FXML private TextField txt_Copper;
    @FXML private Label lbl_Info;
    @FXML private Label lbl_Gold;
    @FXML private Label lbl_Silver;
    @FXML private Label lbl_Copper;
    @FXML private Label lbl_Error;
    @FXML private TextField txt_Multiplier;
    @FXML private ImageView gold;
    @FXML private ImageView silver;
    @FXML private ImageView copper;
    @FXML private Label added;
    @FXML private Button btn_Mul;
    @FXML private Button btn_Result;
    @FXML private Button btn_Reset;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        lbl_Title.setText("GOLD MULTIPLIER");
        lbl_Title.setAlignment(Pos.BASELINE_CENTER);
        lbl_Sub1.setText("Input the amount and the multiplier");
        lbl_Sub1.setAlignment(Pos.BASELINE_CENTER);
        lbl_Info.setText("Press MULT to add another multiplication, then RESULT.");
        lbl_Info.setAlignment(Pos.BASELINE_CENTER);

        txt_Gold.setPromptText("Gold");
        txt_Silver.setPromptText("Silver");
        txt_Copper.setPromptText("Copper");
        txt_Multiplier.setPromptText("number");

        ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper, added);
        ViewHelper.hideError(lbl_Error);

        ViewHelper.tooltip(txt_Gold, "Gold part of the amount to multiply.");
        ViewHelper.tooltip(txt_Silver, "Silver part of the amount to multiply.");
        ViewHelper.tooltip(txt_Copper, "Copper part of the amount to multiply.");
        ViewHelper.tooltip(txt_Multiplier, "Whole number multiplier. For example, 3 multiplies the amount by three.");
        ViewHelper.tooltip(btn_Mul, "Multiply the amount and add it to the total.");
        ViewHelper.tooltip(btn_Result, "Show the accumulated total.");
        ViewHelper.tooltip(btn_Reset, "Clear the total and all fields.");
    }

    @FXML
    public void handleMore() {
        try {
            Coins amount = CoinParser.parseParts(
                    txt_Gold.getText(), txt_Silver.getText(), txt_Copper.getText());
            long factor = parseFactor();

            multiplyService.accumulate(amount, factor);

            ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_Multiplier);
            ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
            ViewHelper.hideError(lbl_Error);
            ViewHelper.showTemporary(added, 1);
        } catch (IllegalArgumentException exception) {
            ViewHelper.showError(lbl_Error, exception);
        }
    }

    @FXML
    public void showResult() {
        Coins total = multiplyService.total();

        ViewHelper.setMoney(lbl_Gold, lbl_Silver, lbl_Copper, total);
        ViewHelper.visible(true, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
        ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_Multiplier);
        ViewHelper.hideError(lbl_Error);
    }

    @FXML
    public void reset() {
        multiplyService.reset();
        ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_Multiplier);
        ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
        ViewHelper.hideError(lbl_Error);
    }

    private long parseFactor() {
        String raw = txt_Multiplier.getText();
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Enter a multiplier");
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("The multiplier must be a whole number");
        }
    }
}
