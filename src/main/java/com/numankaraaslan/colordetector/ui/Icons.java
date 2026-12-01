package com.numankaraaslan.colordetector.ui;

import javafx.scene.shape.SVGPath;

/** Small icons drawn as vector paths, so they scale with the canvas like everything else. Their colors are in game.css. */
final class Icons
{
    /** A heart, 32 wide and 28 high: two round lobes on top, the point at the bottom middle. */
    private static final String HEART = "M16,28 C16,28 0,18.5 0,9 C0,4 4,0 8.5,0 C11.8,0 14.6,1.9 16,4.6 C17.4,1.9 20.2,0 23.5,0 C28,0 32,4 32,9 C32,18.5 16,28 16,28 Z";

    private Icons()
    {
    }

    /** A heart of the lives ({@code heart}; {@code :lost} once its life is gone). */
    static SVGPath heart()
    {
        SVGPath path = new SVGPath();
        path.setContent(HEART);
        path.getStyleClass().add("heart");
        path.setMouseTransparent(true);
        return path;
    }
}
