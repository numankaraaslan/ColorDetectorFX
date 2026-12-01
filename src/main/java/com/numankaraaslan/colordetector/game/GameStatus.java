package com.numankaraaslan.colordetector.game;

/** Where a game stands. */
public enum GameStatus
{
    /** Cells can still be picked. */
    PLAYING,
    /** The odd cell of the last level was found. */
    WON,
    /** The last life was lost. */
    LOST,
    /** The player gave up. */
    GAVE_UP
}
