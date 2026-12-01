package com.numankaraaslan.colordetector.game;

/**
 * One grid: {@code size} by {@code size} cells in the base color, except the odd cell. Cells are numbered row by row
 * from 0, top left first: the cell in row {@code r} and column {@code c} is {@code r * size + c}.
 *
 * @param level      the level of the grid, from 1
 * @param size       cells per side
 * @param oddCell    the number of the odd cell
 * @param colors     the base color and the odd one
 * @param difference the difference of the level, in the unit of the color model
 */
public record Round(int level, int size, int oddCell, ColorPair colors, double difference)
{
    public Round
    {
        if (level < 1 || size < 1)
        {
            throw new IllegalArgumentException("A grid needs a level and a size of at least 1, not " + level + " and " + size);
        }
        if (oddCell < 0 || oddCell >= size * size)
        {
            throw new IllegalArgumentException("A " + size + " x " + size + " grid has no cell " + oddCell);
        }
        if (colors == null)
        {
            throw new IllegalArgumentException("A grid needs its colors");
        }
    }

    /** How many cells the grid has. */
    public int cells()
    {
        return size * size;
    }
}
