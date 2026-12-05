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
import org.example.demo.services.SumService;
import org.example.demo.services.impl.SumServiceImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class SumController implements Initializable {

    private final SumService sumService = new SumServiceImpl();

    @FXML private Label labelTitleSum;
    @FXML private Label labelSubTitleSum1;
    @FXML private Label labelSubTitleSum2;
    @FXML private Label lbl_Gold;
    @FXML private Label lbl_Silver;
    @FXML private Label lbl_Copper;
    @FXML private TextField txtSumGold;
    @FXML private TextField txtSumSilver;
    @FXML private TextField txtSumCopper;
    @FXML private Label lblError;
    @FXML private ImageView gold;
    @FXML private ImageView silver;
    @FXML private ImageView copper;
    @FXML private Label added;
    @FXML private Button buttonSumPlus;
    @FXML private Button buttonSumResult;
    @FXML private Button btnReset;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        labelTitleSum.setText("GOLD SUMATORY");
        labelTitleSum.setAlignment(Pos.BASELINE_CENTER);
        labelSubTitleSum1.setText("Input the amounts for each currency");
        labelSubTitleSum1.setAlignment(Pos.BASELINE_CENTER);
        labelSubTitleSum2.setText("Press SUM to add another amount, then RESULT.");
        labelSubTitleSum2.setAlignment(Pos.BASELINE_CENTER);

        txtSumGold.setPromptText("gold");
        txtSumSilver.setPromptText("silver");
        txtSumCopper.setPromptText("copper");

        ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper, added);
        ViewHelper.hideError(lblError);

        ViewHelper.tooltip(txtSumGold, "Gold coins. Decimals are allowed, for example 1.5.");
        ViewHelper.tooltip(txtSumSilver, "Silver coins. 100 silver = 1 gold.");
        ViewHelper.tooltip(txtSumCopper, "Copper coins. 100 copper = 1 silver.");
        ViewHelper.tooltip(buttonSumPlus, "Add the current amount to the total. You can press it several times.");
        ViewHelper.tooltip(buttonSumResult, "Show the accumulated total.");
        ViewHelper.tooltip(btnReset, "Clear the total and all fields.");
    }

    @FXML
    public void sumValue() {
        try {
            Coins amount = CoinParser.parseParts(
                    txtSumGold.getText(), txtSumSilver.getText(), txtSumCopper.getText());

            sumService.add(amount);

            ViewHelper.clear(txtSumGold, txtSumSilver, txtSumCopper);
            ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
            ViewHelper.hideError(lblError);
            ViewHelper.showTemporary(added, 1);
        } catch (IllegalArgumentException exception) {
            ViewHelper.showError(lblError, exception);
        }
    }

    @FXML
    public void showResult() {
        Coins total = sumService.total();

        ViewHelper.setMoney(lbl_Gold, lbl_Silver, lbl_Copper, total);
        ViewHelper.visible(true, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
        ViewHelper.clear(txtSumGold, txtSumSilver, txtSumCopper);
        ViewHelper.hideError(lblError);
    }

    @FXML
    public void reset() {
        sumService.reset();
        ViewHelper.clear(txtSumGold, txtSumSilver, txtSumCopper);
        ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
        ViewHelper.hideError(lblError);
    }
}
