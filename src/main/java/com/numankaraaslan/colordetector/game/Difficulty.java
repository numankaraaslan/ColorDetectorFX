package com.numankaraaslan.colordetector.game;

/**
 * The difficulty curve: the difference of every level. It is the first difference on level 1, shrinks every level, and is
 * the last difference of the color model ({@link ColorModel#last}) on the last level.
 *
 * <p>The curve is {@code last * (first / last) ^ (1 - t ^ hold)}, where {@code t} runs from 0 on level 1 to 1 on the last
 * level and {@code hold} comes from the color model ({@link ColorModel#hold}). With a hold of 1 the difference shrinks by
 * the same share every level (a geometric curve), because the eye judges a change by its size next to the colors, not by
 * its size in numbers: 40 to 36 feels like 10 to 9. A bigger hold keeps the difference high for longer and lets it fall
 * faster towards the end.</p>
 *
 * <p>A model that counts in whole steps (RGB) takes the whole numbers nearest to the curve that still go down by at least
 * one every level. That needs at least one step per level between the first and the last difference
 * ({@link GameSettings#levelsFit}).</p>
 *
 * <p>This is the place to tune how the game gets harder.</p>
 */
public final class Difficulty
{
    private Difficulty()
    {
    }

    /** The difference of every level of a game with these settings, level 1 first. */
    public static double[] differences(GameSettings settings)
    {
        return differences(settings.model(), settings.firstDifference(), settings.levels());
    }

    /**
     * The difference of every level, level 1 first: {@code first} on level 1, the last difference of the model on the
     * last level.
     *
     * @throws IllegalArgumentException for fewer than one level or a first difference not above the last one, and for a
     *                                  whole-step model with more levels than steps between the two
     */
    public static double[] differences(ColorModel model, int first, int levels)
    {
        double last = model.last();
        if (levels < 1 || first <= last)
        {
            throw new IllegalArgumentException("Need at least one level and a first difference above " + last + ", not " + levels + " and " + first);
        }
        if (levels == 1)
        {
            return new double[] { first };
        }
        double[] curve = new double[levels];
        for (int index = 0; index < levels; index++)
        {
            double done = (double) index / (levels - 1);
            curve[index] = last * Math.pow(first / last, 1 - Math.pow(done, model.hold()));
        }
        if (model.whole())
        {
            return wholeSteps(curve, first, (int) Math.ceil(last), levels);
        }
        return curve;
    }

    /**
     * The whole numbers nearest to the curve that go down by at least one every level, from {@code first} on level 1 to
     * {@code last} on the last. Coming back from the end, every level gets at least one more than the next; going forward
     * again, at least one less than the one before. Both hold at once, since there are no more levels than steps from
     * first to last.
     */
    private static double[] wholeSteps(double[] curve, int first, int last, int levels)
    {
        if (first - last < levels - 1)
        {
            throw new IllegalArgumentException(levels + " levels down to " + last + " need a first difference of at least " + (last + levels - 1) + ", not " + first);
        }
        double[] values = new double[levels];
        values[levels - 1] = last;
        for (int index = levels - 2; index >= 0; index--)
        {
            values[index] = Math.max(Math.round(curve[index]), values[index + 1] + 1);
        }
        values[0] = first;
        for (int index = 1; index < levels; index++)
        {
            values[index] = Math.min(values[index], values[index - 1] - 1);
        }
        return values;
    }
}
