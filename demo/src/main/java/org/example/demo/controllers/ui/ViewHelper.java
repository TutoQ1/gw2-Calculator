package org.example.demo.controllers.ui;

import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;
import org.example.demo.model.Coins;

/**
 * Small UI helpers shared by the controllers. Keeping these here removes the
 * duplicated 3/4-argument boilerplate that used to live in every controller.
 */
public final class ViewHelper {

    private ViewHelper() {
    }

    public static void clear(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
    }

    public static void visible(boolean visible, Node... nodes) {
        for (Node node : nodes) {
            node.setVisible(visible);
        }
    }

    public static void showError(Label label, String message) {
        label.setText(message);
        label.setAlignment(Pos.BASELINE_CENTER);
        label.setVisible(true);
    }

    public static void showError(Label label, Throwable error) {
        String message = error == null ? null : error.getMessage();
        showError(label, message == null || message.isBlank() ? "Unexpected error" : message);
    }

    public static void hideError(Label label) {
        label.setVisible(false);
        label.setText("");
    }

    public static void showTemporary(Node node, double seconds) {
        node.setVisible(true);
        PauseTransition pause = new PauseTransition(Duration.seconds(seconds));
        pause.setOnFinished(event -> node.setVisible(false));
        pause.play();
    }

    public static void tooltip(Node node, String text) {
        Tooltip.install(node, new Tooltip(text));
    }

    /**
     * Writes the gold/silver/copper parts into the three result labels. A
     * negative result is displayed on the highest non-zero part so it stays
     * readable.
     */
    public static void setMoney(Label gold, Label silver, Label copper, Coins coins) {
        long goldPart = coins.goldPart();
        long silverPart = coins.silverPart();
        long copperPart = coins.copperPart();

        if (!coins.isNegative()) {
            gold.setText(Long.toString(goldPart));
            silver.setText(Long.toString(silverPart));
            copper.setText(Long.toString(copperPart));
            return;
        }

        if (goldPart > 0) {
            gold.setText("-" + goldPart);
            silver.setText(Long.toString(silverPart));
            copper.setText(Long.toString(copperPart));
        } else if (silverPart > 0) {
            gold.setText("0");
            silver.setText("-" + silverPart);
            copper.setText(Long.toString(copperPart));
        } else {
            gold.setText("0");
            silver.setText("0");
            copper.setText("-" + copperPart);
        }
    }

    public static void setMoney(Label label, Coins coins) {
        label.setText(coins.format());
    }
}
