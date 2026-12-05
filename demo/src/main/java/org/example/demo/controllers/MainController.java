package org.example.demo.controllers;

import javafx.fxml.FXML;
import org.example.demo.AppContext;

/**
 * Root controller for {@code Main.fxml}. It wires the shared services into the
 * tabs that need them.
 */
public class MainController {

    @FXML private ChangeController changeController;
    @FXML private TpController tpValuerController;
    @FXML private TpPricesController tpPricesController;

    public void setContext(AppContext context) {
        changeController.setHostServices(context.hostServices());
        tpValuerController.setContext(context);
        tpPricesController.setContext(context);
    }
}
