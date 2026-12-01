package com.numankaraaslan.colordetector.game;

/**
 * The two colors of a grid: {@code base} for every cell but one, {@code odd} for the odd one. They always differ.
 *
 * @param base the color of every cell but the odd one
 * @param odd  the color of the odd cell
 */
public record ColorPair(Rgb base, Rgb odd)
{
    public ColorPair
    {
        if (base == null || odd == null)
        {
            throw new IllegalArgumentException("A grid needs two colors");
        }
        if (base.equals(odd))
        {
            throw new IllegalArgumentException("The odd color must differ from the base color, " + base.hex());
        }
    }
}
