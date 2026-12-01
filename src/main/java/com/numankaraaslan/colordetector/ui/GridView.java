package com.numankaraaslan.colordetector.ui;

import com.numankaraaslan.colordetector.game.Round;
import javafx.animation.Animation;
import javafx.css.PseudoClass;
import javafx.event.EventHandler;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * The grid: {@code size} by {@code size} square cells on a square of fixed size, so more cells means smaller cells. It
 * paints a {@link Round}: the odd cell in the odd color, every other cell in the base color, and nothing else sets the
 * odd cell apart. On top of the cells come the hover ring (around the cell under the mouse), the crosses of wrong picks,
 * and the ring of the odd cell once it's found or shown. A press of the main mouse button picks the cell under it. The
 * cells a hint took out of play disappear. While the game is paused the cells are covered.
 *
 * <p>The cells are plain rectangles with the colors of the round and no style class: no CSS, effect, opacity or shape
 * may lie on a cell while it's in play, since that would change the colors the player compares. The rings lie around
 * the cells, not on them.</p>
 */
final class GridView extends StackPane
{
    private static final PseudoClass INTERACTIVE = PseudoClass.getPseudoClass("interactive");
    /** The gap between cells, as a share of the distance from one cell to the next, and its limits in pixels. */
    private static final double GAP_SHARE = 0.08;
    private static final double MIN_GAP = 1;
    private static final double MAX_GAP = 12;
    /** The corner arc of the cells, as a share of the cell size, and its limit. */
    private static final double ARC_SHARE = 0.18;
    private static final double MAX_ARC = 18;
    /** The band of the rings of found and shown cells, as a share of the cell size, and its limits. */
    private static final double RING_SHARE = 0.1;
    private static final double MIN_RING = 3;
    private static final double MAX_RING = 8;
    /** The band of the hover ring: thinner, it's always there. */
    private static final double HOVER_SHARE = 0.07;
    private static final double MIN_HOVER = 2.5;
    private static final double MAX_HOVER = 5;
    /** The cross of a wrong pick, as a share of the cell size, and the thickness of its arms as a share of the cross. */
    private static final double CROSS_SHARE = 0.55;
    private static final double CROSS_ARM = 0.24;
    /** How far a wrongly picked cell shakes, as a share of the cell size. */
    private static final double SHAKE_SHARE = 0.12;
    /** The soft rainbow of the preview: its hues run from 0 to this many degrees, from corner to corner. */
    private static final double PREVIEW_HUES = 300;
    private static final double PREVIEW_SATURATION = 0.42;
    private static final double PREVIEW_BRIGHTNESS = 0.92;

    private final double side;
    private final GameScreen screen;
    private final Pane cellLayer = new Pane();
    private final Pane markLayer = new Pane();
    private final Pane hoverLayer = new Pane();
    private final Ring hoverRing = new Ring("ring-hover");
    private final Label pausedLabel = Ui.label("Paused", "grid-paused");
    private Rectangle[] cells = new Rectangle[0];
    /** The cells a hint took out of play, by cell. */
    private boolean[] hidden = new boolean[0];
    /** The cross on each wrongly picked cell, by cell (null for none). */
    private Polygon[] crosses = new Polygon[0];
    /** Cells per side. */
    private int size;
    /** From the start of one cell to the start of the next. */
    private double pitch;
    private double gap;
    private double cellSize;
    private double arc;
    /** The cell under the mouse, or -1. */
    private int hovered = -1;
    private boolean interactive;
    private boolean covered;
    private Animation pulse;
    private boolean mouseInside;
    private double mouseX;
    private double mouseY;

    /**
     * @param side   the width and height of the grid
     * @param screen the screen that gets the picks, or null for a grid that only shows (the examples of How to play)
     */
    GridView(double side, GameScreen screen)
    {
        this.side = side;
        this.screen = screen;
        getStyleClass().add("grid");
        Ui.fixSize(this, side, side);
        cellLayer.setMouseTransparent(true);
        markLayer.setMouseTransparent(true);
        hoverLayer.setMouseTransparent(true);
        hoverLayer.getChildren().add(hoverRing);
        hoverRing.setVisible(false);
        pausedLabel.setVisible(false);
        getChildren().addAll(cellLayer, markLayer, hoverLayer, pausedLabel);
        if (screen != null)
        {
            MouseWatcher watcher = new MouseWatcher();
            setOnMouseMoved(watcher);
            setOnMouseDragged(watcher);
            setOnMouseExited(watcher);
            setOnMousePressed(watcher);
        }
    }

    /** Paints a round: every cell in the base color but the odd one, no marks, and the hover ring where the mouse is. */
    void show(Round round)
    {
        layoutCells(round.size());
        Color base = Ui.color(round.colors().base());
        Color odd = Ui.color(round.colors().odd());
        for (int cell = 0; cell < cells.length; cell++)
        {
            cells[cell].setTranslateX(0);
            cells[cell].setVisible(true);
            cells[cell].setFill(cell == round.oddCell() ? odd : base);
        }
        clearMarks();
        followMouse();
    }

    /** A hint took cells out of play: they disappear, with their crosses, and the hover ring skips them. */
    void hide(boolean[] outOfPlay)
    {
        for (int cell = 0; cell < cells.length; cell++)
        {
            hidden[cell] = outOfPlay[cell];
            cells[cell].setVisible(!hidden[cell]);
            if (crosses[cell] != null)
            {
                crosses[cell].setVisible(!hidden[cell]);
            }
        }
        followMouse();
    }

    /** The grid before the first game: cells in a soft rainbow, from corner to corner. */
    void showPreview(int newSize)
    {
        layoutCells(newSize);
        double steps = Math.max(1, 2 * (size - 1));
        for (int cell = 0; cell < cells.length; cell++)
        {
            double share = (cell / size + cell % size) / steps;
            cells[cell].setVisible(true);
            cells[cell].setFill(Color.hsb(share * PREVIEW_HUES, PREVIEW_SATURATION, PREVIEW_BRIGHTNESS));
        }
        clearMarks();
        followMouse();
    }

    /** Whether the grid takes picks: then it shows the hover ring, and the hand over the cells. */
    void setInteractive(boolean on)
    {
        interactive = on;
        pseudoClassStateChanged(INTERACTIVE, on);
        placeHover(hovered);
    }

    /** Covers the cells (and their marks) while the game is paused, so they can't be studied meanwhile. */
    void setCovered(boolean on)
    {
        covered = on;
        cellLayer.setVisible(!on);
        markLayer.setVisible(!on);
        pausedLabel.setVisible(on);
        placeHover(hovered);
    }

    /** A wrong pick: a cross on the cell, and the cell shakes. */
    void markMiss(int cell)
    {
        double half = cellSize * CROSS_SHARE / 2;
        double arm = half * CROSS_ARM;
        // a plus sign around (0, 0), turned into a cross
        Polygon cross = new Polygon(arm, half, -arm, half, -arm, arm, -half, arm, -half, -arm, -arm, -arm, -arm, -half, arm, -half, arm, -arm, half, -arm, half, arm, arm, arm);
        cross.getStyleClass().add("cell-cross");
        cross.setRotate(45);
        cross.setLayoutX(x(cell) + cellSize / 2);
        cross.setLayoutY(y(cell) + cellSize / 2);
        markLayer.getChildren().add(cross);
        crosses[cell] = cross;
        Animations.pop(cross, 0.4, 0);
        Animations.shake(cells[cell], cellSize * SHAKE_SHARE);
        Animations.shake(cross, cellSize * SHAKE_SHARE);
    }

    /** The odd cell, found: a green ring around it, which snaps into place unless {@code animate} is false. */
    void markFound(int cell, boolean animate)
    {
        Ring ring = ring(cell, "ring-found");
        if (animate)
        {
            Animations.pop(ring, 1.4, 0);
        }
    }

    /** The odd cell, shown after a time-up, a loss or giving up: a red ring around it, which pulses until the next grid. */
    void reveal(int cell)
    {
        Ring ring = ring(cell, "ring-reveal");
        stopPulse();
        pulse = Animations.pulse(ring);
    }

    private Ring ring(int cell, String styleClass)
    {
        Ring ring = new Ring(styleClass);
        ring.place(x(cell), y(cell), cellSize, arc, limit(cellSize * RING_SHARE, MIN_RING, MAX_RING));
        markLayer.getChildren().add(ring);
        return ring;
    }

    /** Lays out {@code newSize} x {@code newSize} cells. The cells stay when the size does: only their colors change. */
    private void layoutCells(int newSize)
    {
        if (newSize == size && cells.length == size * size)
        {
            return;
        }
        size = newSize;
        pitch = side / size;
        gap = limit(pitch * GAP_SHARE, MIN_GAP, MAX_GAP);
        cellSize = pitch - gap;
        arc = Math.min(MAX_ARC, cellSize * ARC_SHARE);
        cells = new Rectangle[size * size];
        for (int cell = 0; cell < cells.length; cell++)
        {
            Rectangle rectangle = new Rectangle(x(cell), y(cell), cellSize, cellSize);
            rectangle.setArcWidth(arc);
            rectangle.setArcHeight(arc);
            cells[cell] = rectangle;
        }
        cellLayer.getChildren().setAll(cells);
    }

    /** The left of a cell: half a gap in from its share of the grid. */
    private double x(int cell)
    {
        return cell % size * pitch + gap / 2;
    }

    /** The top of a cell. */
    private double y(int cell)
    {
        return cell / size * pitch + gap / 2;
    }

    /**
     * The cell at a point of the grid, or -1 outside it and on a cell a hint hid. Every cell owns the half gaps around it,
     * so no point is in between.
     */
    private int cellAt(double pointX, double pointY)
    {
        if (size == 0 || pointX < 0 || pointY < 0 || pointX >= side || pointY >= side)
        {
            return -1;
        }
        int column = Math.min(size - 1, (int) (pointX / pitch));
        int row = Math.min(size - 1, (int) (pointY / pitch));
        int cell = row * size + column;
        return hidden[cell] ? -1 : cell;
    }

    /** Puts the hover ring around a cell (-1 for none). It only shows while the grid takes picks, never on a hidden cell. */
    private void placeHover(int cell)
    {
        hovered = cell;
        boolean visible = interactive && !covered && cell >= 0 && cell < cells.length && !hidden[cell];
        hoverRing.setVisible(visible);
        if (visible)
        {
            hoverRing.place(x(cell), y(cell), cellSize, arc, limit(cellSize * HOVER_SHARE, MIN_HOVER, MAX_HOVER));
        }
    }

    /** After a new grid: the hover ring goes around the cell under the mouse, if the mouse is over the grid. */
    private void followMouse()
    {
        placeHover(mouseInside ? cellAt(mouseX, mouseY) : -1);
    }

    /** Takes off every mark (crosses, rings) and brings every cell back into play: a new grid. */
    private void clearMarks()
    {
        stopPulse();
        markLayer.getChildren().clear();
        hidden = new boolean[cells.length];
        crosses = new Polygon[cells.length];
    }

    private void stopPulse()
    {
        if (pulse != null)
        {
            pulse.stop();
            pulse = null;
        }
    }

    private static double limit(double value, double min, double max)
    {
        return Math.max(min, Math.min(max, value));
    }

    /** Moves the hover ring with the mouse, and turns a press of the main button into a pick. */
    private final class MouseWatcher implements EventHandler<MouseEvent>
    {
        @Override
        public void handle(MouseEvent event)
        {
            if (event.getEventType() == MouseEvent.MOUSE_EXITED)
            {
                mouseInside = false;
                placeHover(-1);
                return;
            }
            mouseInside = true;
            mouseX = event.getX();
            mouseY = event.getY();
            int cell = cellAt(mouseX, mouseY);
            placeHover(cell);
            if (event.getEventType() == MouseEvent.MOUSE_PRESSED && event.getButton() == MouseButton.PRIMARY && cell >= 0)
            {
                screen.pick(cell);
            }
        }
    }
}
