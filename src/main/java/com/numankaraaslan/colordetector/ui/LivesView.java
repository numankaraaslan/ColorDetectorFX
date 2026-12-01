package com.numankaraaslan.colordetector.ui;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.shape.SVGPath;

/** The lives as a row of hearts: full ones for the lives left, empty ones ({@code :lost}) for the lives lost. */
final class LivesView extends HBox
{
    private static final PseudoClass LOST = PseudoClass.getPseudoClass("lost");

    private SVGPath[] hearts = new SVGPath[0];

    /** The room between two hearts: small enough that the most lives (9) fit in the Lives card. */
    private static final double GAP = 4;

    LivesView()
    {
        super(GAP);
        getStyleClass().add("lives");
        setAlignment(Pos.CENTER_LEFT);
    }

    /** Shows {@code lives} full hearts out of {@code total}. */
    void show(int lives, int total)
    {
        if (hearts.length != total)
        {
            hearts = new SVGPath[total];
            for (int index = 0; index < total; index++)
            {
                hearts[index] = Icons.heart();
            }
            getChildren().setAll(hearts);
        }
        for (int index = 0; index < hearts.length; index++)
        {
            hearts[index].pseudoClassStateChanged(LOST, index >= lives);
        }
    }

    /** A life was lost and {@code lives} are left: the heart that just emptied pops, so the player sees it. */
    void lose(int lives)
    {
        show(lives, hearts.length);
        if (lives >= 0 && lives < hearts.length)
        {
            Animations.pop(hearts[lives], 1.7, 0);
        }
    }
}
