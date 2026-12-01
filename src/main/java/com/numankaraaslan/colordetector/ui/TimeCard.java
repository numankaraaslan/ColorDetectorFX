package com.numankaraaslan.colordetector.ui;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The card with the time left of a grid in a timed game: the whole seconds, and a bar that runs down. In the last
 * seconds both turn red ({@code :low}). The {@link Countdown} updates it every frame.
 */
final class TimeCard extends VBox
{
    private static final PseudoClass LOW = PseudoClass.getPseudoClass("low");
    /** From this many seconds left the time shows in red. */
    private static final double LOW_SECONDS = 3;
    /** The bar fills the width of the card, inside its padding. */
    private static final double BAR_WIDTH = 352;
    private static final double BAR_HEIGHT = 14;

    private final Label value = Ui.label("", "big-value");
    private final Region fill = new Region();

    TimeCard()
    {
        super(8);
        getStyleClass().addAll("card", "time-card");
        Region track = new Region();
        track.getStyleClass().add("time-track");
        Ui.fixSize(track, BAR_WIDTH, BAR_HEIGHT);
        fill.getStyleClass().add("time-fill");
        StackPane bar = new StackPane(track, fill);
        bar.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(Ui.label("Time left", "card-title"), value, bar);
    }

    /** Shows the time left of a grid, in seconds, out of its whole time. */
    void show(double secondsLeft, double secondsTotal)
    {
        double left = Math.max(0, secondsLeft);
        value.setText((int) Math.ceil(left) + " s");
        double share = secondsTotal > 0 ? Math.min(1, left / secondsTotal) : 0;
        Ui.fixSize(fill, BAR_WIDTH * share, BAR_HEIGHT);
        pseudoClassStateChanged(LOW, left <= LOW_SECONDS);
    }
}
