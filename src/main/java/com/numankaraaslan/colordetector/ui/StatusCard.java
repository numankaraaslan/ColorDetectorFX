package com.numankaraaslan.colordetector.ui;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * The card at the top left: where the game stands ("Level 7 of 30"), what just happened ("Found it!", "Time's up!"),
 * and the result once the game is over. It reports, it never tells the player what to do.
 */
final class StatusCard extends VBox
{
    private final Label title = Ui.label("", "status-title");
    private final Label detail = Ui.wrapped("", "status-detail");

    StatusCard()
    {
        super(10);
        getStyleClass().addAll("card", "status-card");
        getChildren().addAll(title, detail);
    }

    /**
     * Shows the status.
     *
     * @param titleText  the headline
     * @param tone       an extra style class for the headline ({@code status-good}, {@code status-bad}), or null
     * @param detailText a line under the headline, or null for none
     */
    void show(String titleText, String tone, String detailText)
    {
        title.setText(titleText);
        title.getStyleClass().setAll("label", "status-title");
        if (tone != null)
        {
            title.getStyleClass().add(tone);
        }
        boolean hasDetail = detailText != null;
        detail.setText(hasDetail ? detailText : "");
        Ui.show(detail, hasDetail);
    }
}
