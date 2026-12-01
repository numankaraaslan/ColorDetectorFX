package com.numankaraaslan.colordetector.ui;

import com.numankaraaslan.colordetector.game.ColorPair;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/**
 * The two colors of a grid in one swatch: the base color on the left, the odd color on the right, touching, so even a
 * tiny difference shows at the seam. Under each half, its name. In the Last grid card.
 */
final class SwatchPair extends VBox
{
    private static final double ARC = 16;

    private final Rectangle baseHalf;
    private final Rectangle oddHalf;

    SwatchPair(double width, double height)
    {
        super(8);
        getStyleClass().add("swatch-pair");
        baseHalf = new Rectangle(0, 0, width, height);
        oddHalf = new Rectangle(width / 2, 0, width / 2, height);
        Rectangle clip = new Rectangle(0, 0, width, height);
        clip.setArcWidth(ARC);
        clip.setArcHeight(ARC);
        Group halves = new Group(baseHalf, oddHalf);
        halves.setClip(clip);
        Rectangle outline = new Rectangle(0, 0, width, height);
        outline.getStyleClass().add("swatch-outline");
        Group swatch = new Group(halves, outline);
        HBox captions = new HBox(caption("Others", width / 2), caption("Odd one", width / 2));
        getChildren().addAll(swatch, captions);
    }

    private static Label caption(String name, double width)
    {
        Label caption = Ui.label(name, "swatch-caption");
        caption.setAlignment(Pos.CENTER);
        Ui.fixWidth(caption, width);
        return caption;
    }

    /** Shows the colors of a grid. */
    void show(ColorPair colors)
    {
        baseHalf.setFill(Ui.color(colors.base()));
        oddHalf.setFill(Ui.color(colors.odd()));
    }
}
