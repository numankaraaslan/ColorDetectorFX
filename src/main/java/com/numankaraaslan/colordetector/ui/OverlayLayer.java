package com.numankaraaslan.colordetector.ui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * The top layer of the screen. It holds the open overlays, the newest on top, and lets clicks through to the game
 * while none is open. Whenever an overlay opens or starts closing it tells the screen, which pauses the game while any
 * is open.
 */
final class OverlayLayer extends StackPane
{
    private static final double FADE_IN = 160;
    private static final double FADE_OUT = 130;

    private final List<Overlay> open = new ArrayList<>();
    private Runnable onChange;

    OverlayLayer()
    {
        setPickOnBounds(false);
    }

    /** Called after an overlay opened, and as soon as one starts closing. */
    void setOnChange(Runnable onChange)
    {
        this.onChange = onChange;
    }

    /** Opens an overlay with {@code panel} in the middle; {@code onVeilClicked} may be null. */
    Overlay show(Region panel, Runnable onVeilClicked)
    {
        Overlay overlay = new Overlay(panel, onVeilClicked);
        open.add(overlay);
        getChildren().add(overlay);
        Animations.fade(overlay, 0, 1, FADE_IN, null);
        changed();
        return overlay;
    }

    /** Closes the overlay: it stops taking input at once, fades out and is removed. Safe to call more than once. */
    void close(Overlay overlay)
    {
        if (!open.remove(overlay))
        {
            return;
        }
        overlay.setMouseTransparent(true);
        Animations.fade(overlay, overlay.getOpacity(), 0, FADE_OUT, new Remove(overlay));
        changed();
    }

    /** True while this overlay is open (not closed or closing). */
    boolean isOpen(Overlay overlay)
    {
        return overlay != null && open.contains(overlay);
    }

    /** True when no overlay is open. */
    boolean isEmpty()
    {
        return open.isEmpty();
    }

    /** The newest open overlay, or null. */
    Overlay top()
    {
        return open.isEmpty() ? null : open.get(open.size() - 1);
    }

    private void changed()
    {
        if (onChange != null)
        {
            onChange.run();
        }
    }

    /** Takes a faded-out overlay off the layer. */
    private final class Remove implements Runnable
    {
        private final Overlay overlay;

        Remove(Overlay overlay)
        {
            this.overlay = overlay;
        }

        @Override
        public void run()
        {
            getChildren().remove(overlay);
        }
    }
}
