package com.numankaraaslan.colordetector.game;

/**
 * How the odd cell's color differs from the others, and the unit the difference of a level is counted in.
 *
 * <ul>
 * <li>{@link #RGB}: the red, green and blue values (0 to 255) of the odd cell are each a little higher or lower than the
 * others'. The difference is the sum of the three changes, a whole number.</li>
 * <li>{@link #HSB}: one of hue (in degrees), saturation or brightness (in percent) is off, picked at random for every
 * grid. HSB is the model JavaFX uses; HSV, HSL and HSI are close cousins of it.</li>
 * <li>{@link #OKLAB}: the two colors are a set distance apart in OKLab, a color space made so that equal distances look
 * about equally different, whatever the colors. The difference is that distance times 100; most people stop seeing a
 * difference at about 2.</li>
 * </ul>
 *
 * <p>Each model has its own range for the first difference (the difference of level 1), its own default, its own
 * difference on the last level ({@link #last}) and its own shape of the difficulty curve ({@link #hold}). Only RGB counts
 * in whole steps; the other two take any value, so their differences may have decimals.</p>
 */
public enum ColorModel
{
    RGB(20, 300, 120, 9, true, 1.5),
    HSB(10, 90, 60, 2.5, false, 1),
    OKLAB(10, 40, 30, 1, false, 1);

    private final int minFirst;
    private final int maxFirst;
    private final int defaultFirst;
    private final double last;
    private final boolean whole;
    private final double hold;

    ColorModel(int minFirst, int maxFirst, int defaultFirst, double last, boolean whole, double hold)
    {
        this.minFirst = minFirst;
        this.maxFirst = maxFirst;
        this.defaultFirst = defaultFirst;
        this.last = last;
        this.whole = whole;
        this.hold = hold;
    }

    /** The smallest first difference the menu offers. */
    public int minFirst()
    {
        return minFirst;
    }

    /** The largest first difference the menu offers. */
    public int maxFirst()
    {
        return maxFirst;
    }

    /** The first difference a new choice of this model starts with. */
    public int defaultFirst()
    {
        return defaultFirst;
    }

    /**
     * The difference of the last level: the edge of what sharp eyes can see, the same for all three models. OKLab ends at
     * 1, half of the 2 at which most people stop seeing a difference: hard, but it can be won. RGB and HSB end where a
     * typical grid of theirs looks as different as that (about 1 in OKLab): RGB at 9, since one RGB step is only about 0.1
     * in OKLab, and HSB at 2.5, since a hue or saturation change looks less than half as big as a brightness change of the
     * same number.
     */
    public double last()
    {
        return last;
    }

    /**
     * True when the difference only takes whole values. Then every level needs a whole difference of its own, down to the
     * last one, so there can't be more levels than {@code first - last + 1}.
     */
    public boolean whole()
    {
        return whole;
    }

    /**
     * How long the difference holds up before it falls (the power of the curve, see {@link Difficulty}). With 1 it
     * shrinks by the same share every level; with more it stays higher for longer and falls faster towards the end.
     *
     * <p>OKLab and HSB use 1: with the defaults, a typical grid gets too close to see (below 2 in OKLab) at about level 25
     * of 30, and the levels after it are for sharp eyes. RGB uses 1.5 to get there just as late: its default first
     * difference, 120, is only about 13 in OKLab, so it has less room to shrink.</p>
     */
    public double hold()
    {
        return hold;
    }
}
