package com.numankaraaslan.colordetector.game;

/** What picking a cell did. */
public enum Pick
{
    /** The odd cell: the level is done. */
    HIT,
    /** Another cell: a life is lost. */
    MISS,
    /** A cell that can't be picked: one already picked wrongly in this grid, or one a hint hid. Nothing happens. */
    IGNORED
}
