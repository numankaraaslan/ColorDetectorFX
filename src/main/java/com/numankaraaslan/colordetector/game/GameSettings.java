package com.numankaraaslan.colordetector.game;

/**
 * The options of one game.
 *
 * <p>The game has {@code levels} levels. The difference between the odd color and the others is
 * {@code firstDifference} on level 1 and shrinks every level, down to the last difference of the model on the last level
 * (see {@link Difficulty}); its unit depends on the color {@code model}. The grid has {@code gridSize} cells per side; when it is {@code growing}, it
 * gets one more cell per side every level, up to {@code largestGrid}. The player has {@code lives} lives: every wrong
 * cell, and every grid whose time runs out, costs one. The player has {@code hints} hints for the whole game: each hides
 * half of what's left of a grid (see {@link Game#hint}). With {@code seconds} above 0, every grid has that many
 * seconds.</p>
 *
 * @param model           how the odd color differs
 * @param firstDifference the difference of level 1, in the unit of the model
 * @param levels          how many levels the game has
 * @param lives           how many lives the player has
 * @param hints           how many hints the player has, for the whole game
 * @param gridSize        cells per side on level 1
 * @param growing         whether the grid gets one more cell per side every level
 * @param largestGrid     the most cells per side a growing grid gets
 * @param seconds         the time for one grid, or 0 for no timer
 */
public record GameSettings(ColorModel model, int firstDifference, int levels, int lives, int hints, int gridSize, boolean growing, int largestGrid, int seconds)
{
    public static final int MIN_LEVELS = 5;
    public static final int MAX_LEVELS = 60;
    public static final int MIN_LIVES = 1;
    public static final int MAX_LIVES = 9;
    /** The most hints per game; 0 is no hints. */
    public static final int MAX_HINTS = 10;
    public static final int MIN_GRID = 3;
    public static final int MAX_GRID = 20;
    public static final int MIN_LARGEST = 5;
    /** Beyond this the cells get too small to click: about 14 pixels on a full HD screen. */
    public static final int MAX_LARGEST = 60;
    /** The most seconds per grid; 0 is no timer. */
    public static final int MAX_SECONDS = 60;

    /**
     * The settings at start-up: OKLab from 30 down to its last difference, 1, in 30 levels, 3 lives, 3 hints, a 7 x 7 grid that doesn't grow,
     * no timer.
     */
    public static final GameSettings DEFAULT = new GameSettings(ColorModel.OKLAB, ColorModel.OKLAB.defaultFirst(), 30, 3, 3, 7, false, 30, 0);

    public GameSettings
    {
        if (model == null)
        {
            throw new IllegalArgumentException("A game needs a color model");
        }
        checkRange("first difference", firstDifference, model.minFirst(), model.maxFirst());
        checkRange("levels", levels, MIN_LEVELS, MAX_LEVELS);
        checkRange("lives", lives, MIN_LIVES, MAX_LIVES);
        checkRange("hints", hints, 0, MAX_HINTS);
        checkRange("grid size", gridSize, MIN_GRID, MAX_GRID);
        checkRange("largest grid", largestGrid, MIN_LARGEST, MAX_LARGEST);
        checkRange("seconds", seconds, 0, MAX_SECONDS);
    }

    /** Cells per side on {@code level} (from 1): the grid size, plus one per level after the first while it grows. */
    public int gridSize(int level)
    {
        if (!growing)
        {
            return gridSize;
        }
        return Math.min(gridSize + level - 1, Math.max(largestGrid, gridSize));
    }

    /**
     * False when the levels can't all get a difference of their own: a model that counts in whole steps (RGB) needs at
     * least one step per level between the first difference and the last, since every level must be harder than the one
     * before.
     */
    public boolean levelsFit()
    {
        return !model.whole() || firstDifference >= smallestFirst();
    }

    /** The smallest first difference that fits the levels of a model that counts in whole steps: one step per level. */
    public int smallestFirst()
    {
        return (int) Math.ceil(model.last()) + levels - 1;
    }

    /** False when a growing grid would have to end smaller than it starts. */
    public boolean gridsFit()
    {
        return !growing || largestGrid >= gridSize;
    }

    /** True when a game can start with these settings. */
    public boolean isPlayable()
    {
        return levelsFit() && gridsFit();
    }

    /** True when every grid has a time limit. */
    public boolean timed()
    {
        return seconds > 0;
    }

    private static void checkRange(String name, int value, int min, int max)
    {
        if (value < min || value > max)
        {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max + ", not " + value);
        }
    }
}
