package com.numankaraaslan.colordetector.ui;

import javafx.animation.AnimationTimer;

/**
 * The time of a grid in a timed game. It counts down only while it isn't paused (the screen pauses it while an overlay
 * is open), shows the time left on its {@link TimeCard} every frame, and runs {@code onTimeUp} once when the time is up.
 */
final class Countdown
{
    private static final double NANOS_PER_SECOND = 1e9;

    private final TimeCard card;
    private final Runnable onTimeUp;
    private final Ticker ticker = new Ticker();
    /** The whole time of the grid, in seconds. */
    private double total;
    /** The seconds that were left when the countdown last stopped ticking (or started). */
    private double left;
    /** When it last started ticking, in {@link System#nanoTime} terms. */
    private long since;
    /** True from {@link #start} until the time is up or {@link #stop} is called. */
    private boolean running;
    private boolean paused;

    Countdown(TimeCard card, Runnable onTimeUp)
    {
        this.card = card;
        this.onTimeUp = onTimeUp;
    }

    /** Starts the full time of a new grid. It ticks at once, unless it's paused: then it waits for the pause to end. */
    void start(int seconds)
    {
        total = seconds;
        left = seconds;
        running = true;
        card.show(left, total);
        if (!paused)
        {
            tick();
        }
    }

    /** Stops the time for good: the grid is done. The card keeps showing the time that was left. */
    void stop()
    {
        if (running && !paused)
        {
            left = timeLeft();
        }
        running = false;
        ticker.stop();
    }

    /** Holds the time while an overlay is open, and lets it run on afterwards. */
    void setPaused(boolean on)
    {
        if (on == paused)
        {
            return;
        }
        if (on && running)
        {
            left = timeLeft();
            ticker.stop();
        }
        paused = on;
        if (!on && running)
        {
            tick();
        }
    }

    private void tick()
    {
        since = System.nanoTime();
        ticker.start();
    }

    private double timeLeft()
    {
        return left - (System.nanoTime() - since) / NANOS_PER_SECOND;
    }

    /** One frame: shows the time left, or ends the countdown when there is none. */
    private void frame()
    {
        double remaining = timeLeft();
        if (remaining > 0)
        {
            card.show(remaining, total);
            return;
        }
        left = 0;
        running = false;
        ticker.stop();
        card.show(0, total);
        onTimeUp.run();
    }

    /** Calls {@link #frame} once per frame while the countdown ticks. */
    private final class Ticker extends AnimationTimer
    {
        @Override
        public void handle(long now)
        {
            frame();
        }
    }
}
