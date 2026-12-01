package com.numankaraaslan.colordetector.ui;

import javafx.scene.Group;
import javafx.scene.shape.Rectangle;

/**
 * A ring around a cell, never on it: a colored band with a thin white line on its inner edge, so it shows on every
 * color. The band's color comes from its style class in game.css ({@code ring-hover}, {@code ring-found},
 * {@code ring-reveal}); its width is set in code, from the cell size.
 */
final class Ring extends Group
{
    private final Rectangle band = new Rectangle();
    private final Rectangle line = new Rectangle();

    Ring(String styleClass)
    {
        band.getStyleClass().addAll("ring-band", styleClass);
        line.getStyleClass().add("ring-line");
        getChildren().addAll(band, line);
        setMouseTransparent(true);
    }

    /**
     * Puts the ring around a square cell.
     *
     * @param x     the left of the cell
     * @param y     the top of the cell
     * @param size  the width and height of the cell
     * @param arc   the corner arc of the cell
     * @param width the width of the band, which lies just outside the cell
     */
    void place(double x, double y, double size, double arc, double width)
    {
        // a stroke is centered on its outline: half a stroke out from the cell, it starts right at the cell's edge
        hug(band, x, y, size, arc, width);
        hug(line, x, y, size, arc, Math.max(1, width / 3));
    }

    private static void hug(Rectangle outline, double x, double y, double size, double arc, double stroke)
    {
        double out = stroke / 2;
        outline.setX(x - out);
        outline.setY(y - out);
        outline.setWidth(size + stroke);
        outline.setHeight(size + stroke);
        outline.setArcWidth(arc + stroke);
        outline.setArcHeight(arc + stroke);
        outline.setStrokeWidth(stroke);
    }
}
