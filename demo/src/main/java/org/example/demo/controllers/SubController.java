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
import org.example.demo.services.SubtractService;
import org.example.demo.services.impl.SubtractServiceImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class SubController implements Initializable {

    private final SubtractService subtractService = new SubtractServiceImpl();
    private Coins lastResult = Coins.ZERO;

    @FXML private Label lbl_Title;
    @FXML private Label lbl_Sub1;
    @FXML private TextField txt_Gold;
    @FXML private TextField txt_Silver;
    @FXML private TextField txt_Copper;
    @FXML private TextField txt_Gold1;
    @FXML private TextField txt_Silver1;
    @FXML private TextField txt_Copper1;
    @FXML private Label lbl_Info;
    @FXML private Label lbl_Gold;
    @FXML private Label lbl_Silver;
    @FXML private Label lbl_Copper;
    @FXML private Label lbl_Error;
    @FXML private Label added;
    @FXML private ImageView gold;
    @FXML private ImageView silver;
    @FXML private ImageView copper;
    @FXML private Button btn_Op;
    @FXML private Button btn_Result;
    @FXML private Button btn_Reset;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        lbl_Title.setText("GOLD SUBTRACTOR");
        lbl_Title.setAlignment(Pos.BASELINE_CENTER);
        lbl_Sub1.setText("Enter the first amount and the amount to subtract");
        lbl_Sub1.setAlignment(Pos.BASELINE_CENTER);
        lbl_Info.setText("The second amount must be less than or equal to the first one.");
        lbl_Info.setAlignment(Pos.BASELINE_CENTER);

        txt_Gold.setPromptText("Gold");
        txt_Silver.setPromptText("Silver");
        txt_Copper.setPromptText("Copper");
        txt_Gold1.setPromptText("Gold");
        txt_Silver1.setPromptText("Silver");
        txt_Copper1.setPromptText("Copper");

        ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper, added);
        ViewHelper.hideError(lbl_Error);

        ViewHelper.tooltip(txt_Gold, "Gold part of the first amount.");
        ViewHelper.tooltip(txt_Silver, "Silver part of the first amount.");
        ViewHelper.tooltip(txt_Copper, "Copper part of the first amount.");
        ViewHelper.tooltip(txt_Gold1, "Gold part of the amount to subtract.");
        ViewHelper.tooltip(txt_Silver1, "Silver part of the amount to subtract.");
        ViewHelper.tooltip(txt_Copper1, "Copper part of the amount to subtract.");
        ViewHelper.tooltip(btn_Op, "Calculate the subtraction.");
        ViewHelper.tooltip(btn_Result, "Show the last subtraction result.");
        ViewHelper.tooltip(btn_Reset, "Clear the fields and the result.");
    }

    @FXML
    public void handleMore() {
        try {
            Coins minuend = CoinParser.parseParts(
                    txt_Gold.getText(), txt_Silver.getText(), txt_Copper.getText());
            Coins subtrahend = CoinParser.parseParts(
                    txt_Gold1.getText(), txt_Silver1.getText(), txt_Copper1.getText());

            lastResult = subtractService.subtract(minuend, subtrahend);

            ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_Gold1, txt_Silver1, txt_Copper1);
            ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
            ViewHelper.hideError(lbl_Error);
            ViewHelper.showTemporary(added, 1);
        } catch (IllegalArgumentException exception) {
            ViewHelper.showError(lbl_Error, exception);
        }
    }

    @FXML
    public void showResult() {
        ViewHelper.setMoney(lbl_Gold, lbl_Silver, lbl_Copper, lastResult);
        ViewHelper.visible(true, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
        ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_Gold1, txt_Silver1, txt_Copper1);
        ViewHelper.hideError(lbl_Error);
    }

    @FXML
    public void reset() {
        lastResult = Coins.ZERO;
        ViewHelper.clear(txt_Gold, txt_Silver, txt_Copper, txt_Gold1, txt_Silver1, txt_Copper1);
        ViewHelper.visible(false, lbl_Gold, lbl_Silver, lbl_Copper, gold, silver, copper);
        ViewHelper.hideError(lbl_Error);
    }
}
