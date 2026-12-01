package com.numankaraaslan.colordetector.game;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * One game: the settings, the level, the lives, the grid being played and the status.
 *
 * <p>Every level has a grid ({@link Round}) with one odd cell. Finding it moves on to the next level, with a new grid,
 * until the last level is found and the game is won. A wrong cell costs a life and the grid stays; picking the same wrong
 * cell again does nothing. When the time of a grid runs out ({@link #timeUp}), that costs a life too, and the level
 * starts over with a new grid. The game is lost with the last life. Lives carry over from level to level.</p>
 *
 * <p>A hint ({@link #hint}) hides the half of the grid that doesn't hold the odd cell; every next hint halves what's
 * left. Hidden cells can't be picked. Hints are for the whole game, and every new grid starts whole again.</p>
 */
public final class Game
{
    private final GameSettings settings;
    private final Random random;
    private final double[] differences;
    /** The cells of the grid that were picked wrongly. */
    private final Set<Integer> missed = new HashSet<>();
    private int level = 1;
    private int lives;
    private int hintsLeft;
    private int hintsUsed;
    private Round round;
    /** The part of the grid still in play, which hints shrink: rows top to bottom - 1, columns left to right - 1. */
    private int top;
    private int left;
    private int bottom;
    private int right;
    private GameStatus status = GameStatus.PLAYING;

    /**
     * A new game at level 1.
     *
     * @throws IllegalArgumentException when the settings aren't playable (see {@link GameSettings#isPlayable})
     */
    public Game(GameSettings settings, Random random)
    {
        if (!settings.isPlayable())
        {
            throw new IllegalArgumentException("No game fits these settings: " + settings);
        }
        this.settings = settings;
        this.random = random;
        differences = Difficulty.differences(settings);
        lives = settings.lives();
        hintsLeft = settings.hints();
        round = newRound();
    }

    public GameSettings settings()
    {
        return settings;
    }

    public GameStatus status()
    {
        return status;
    }

    /** True once the game is won, lost or given up. */
    public boolean isOver()
    {
        return status != GameStatus.PLAYING;
    }

    /** The level being played, from 1. Once the game is over, the level it ended on. */
    public int level()
    {
        return level;
    }

    public int lives()
    {
        return lives;
    }

    /** The grid of the level. Once the game is over, the grid it ended on. */
    public Round round()
    {
        return round;
    }

    /** The difference of a level (from 1), in the unit of the color model. */
    public double difference(int ofLevel)
    {
        return differences[ofLevel - 1];
    }

    /** True when {@code cell} of this grid was picked wrongly. */
    public boolean isMissed(int cell)
    {
        return missed.contains(cell);
    }

    public int hintsLeft()
    {
        return hintsLeft;
    }

    public int hintsUsed()
    {
        return hintsUsed;
    }

    /** True when {@code cell} of this grid is out of play: a hint hid it. */
    public boolean isHidden(int cell)
    {
        int row = cell / round.size();
        int column = cell % round.size();
        return row < top || row >= bottom || column < left || column >= right;
    }

    /** True while a hint can be used: the game is on, a hint is left, and more than the odd cell is still in play. */
    public boolean canHint()
    {
        return status == GameStatus.PLAYING && hintsLeft > 0 && (bottom - top) * (right - left) > 1;
    }

    /**
     * Uses a hint: the part of the grid still in play is cut in two across its longer side (columns when it's square),
     * and the half without the odd cell is hidden. An odd count splits unevenly: 7 columns become 3 and 4.
     *
     * @throws IllegalStateException when no hint can be used (see {@link #canHint})
     */
    public void hint()
    {
        if (!canHint())
        {
            throw new IllegalStateException("No hint can be used now");
        }
        hintsLeft--;
        hintsUsed++;
        int oddRow = round.oddCell() / round.size();
        int oddColumn = round.oddCell() % round.size();
        if (right - left >= bottom - top)
        {
            int middle = left + (right - left) / 2;
            if (oddColumn < middle)
            {
                right = middle;
            }
            else
            {
                left = middle;
            }
        }
        else
        {
            int middle = top + (bottom - top) / 2;
            if (oddRow < middle)
            {
                bottom = middle;
            }
            else
            {
                top = middle;
            }
        }
    }

    /**
     * Picks a cell of the grid. The odd cell finishes the level: on the last level that wins the game, on the others the
     * next level comes with a new grid. Another cell costs a life (the game is lost with the last one), unless it was
     * picked before or a hint hid it: then nothing happens.
     *
     * @throws IllegalStateException    when the game is over
     * @throws IllegalArgumentException when the grid has no such cell
     */
    public Pick pick(int cell)
    {
        checkPlaying();
        if (cell < 0 || cell >= round.cells())
        {
            throw new IllegalArgumentException("The grid has no cell " + cell);
        }
        if (missed.contains(cell) || isHidden(cell))
        {
            return Pick.IGNORED;
        }
        if (cell != round.oddCell())
        {
            missed.add(cell);
            loseLife();
            return Pick.MISS;
        }
        if (level == settings.levels())
        {
            status = GameStatus.WON;
        }
        else
        {
            level++;
            round = newRound();
        }
        return Pick.HIT;
    }

    /**
     * The time of the grid ran out: a life is lost and, unless that was the last one, the level starts over with a new
     * grid (the player saw where the odd cell was).
     *
     * @throws IllegalStateException when the game is over
     */
    public void timeUp()
    {
        checkPlaying();
        loseLife();
        if (status == GameStatus.PLAYING)
        {
            round = newRound();
        }
    }

    /**
     * Gives up: the game ends where it is.
     *
     * @throws IllegalStateException when the game is over
     */
    public void giveUp()
    {
        checkPlaying();
        status = GameStatus.GAVE_UP;
    }

    private void loseLife()
    {
        lives--;
        if (lives == 0)
        {
            status = GameStatus.LOST;
        }
    }

    private void checkPlaying()
    {
        if (status != GameStatus.PLAYING)
        {
            throw new IllegalStateException("The game is over");
        }
    }

    /** A new grid for the level: its size, its difference, new colors, and the odd cell anywhere. All of it in play. */
    private Round newRound()
    {
        missed.clear();
        int size = settings.gridSize(level);
        top = 0;
        left = 0;
        bottom = size;
        right = size;
        double difference = differences[level - 1];
        ColorPair colors = ColorMaker.make(settings.model(), difference, progress(), random);
        return new Round(level, size, random.nextInt(size * size), colors, difference);
    }

    /** How far into the game the level is: 0 on level 1, 1 on the last level. */
    private double progress()
    {
        if (settings.levels() < 2)
        {
            return 0;
        }
        return (double) (level - 1) / (settings.levels() - 1);
    }
}
