package org.example.demo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.example.demo.controllers.MainController;
import org.example.demo.services.impl.BundledItemCatalog;
import org.example.demo.services.impl.TradingPostSaleService;
import org.example.demo.services.gw2.HttpGw2ApiClient;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/org/example/demo/Main.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1024, 720);

        Image icon = new Image(Main.class.getResourceAsStream("/org/example/demo/images/gold.png"));
        stage.getIcons().addAll(icon);

        AppContext context = new AppContext(
                new HttpGw2ApiClient(),
                new BundledItemCatalog(),
                new TradingPostSaleService(),
                getHostServices());

        MainController controller = fxmlLoader.getController();
        controller.setContext(context);

        scene.getStylesheets().add(
                Main.class.getResource("/org/example/demo/styles.css").toExternalForm());

        stage.setTitle("GW2 Calculator");
        stage.setScene(scene);
        stage.show();
    }
}
