package com.numankaraaslan.colordetector.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.util.Duration;

/** The few small animations of the game. Use them on the JavaFX thread. */
final class Animations
{
    private static final double POP_TIME = 220;
    /** A shake moves to one side, then the other, smaller each time, one move every this many ms. */
    private static final double SHAKE_STEP = 45;
    private static final double[] SHAKE_MOVES = { 1, -1, 0.6, -0.6, 0.3, 0 };
    private static final double PULSE_TIME = 420;
    private static final double PULSE_SCALE = 1.12;

    private Animations()
    {
    }

    /** Fades {@code node} from one opacity to another, then runs {@code then} (which may be null). */
    static void fade(Node node, double from, double to, double millis, Runnable then)
    {
        FadeTransition fade = new FadeTransition(Duration.millis(millis), node);
        fade.setFromValue(from);
        fade.setToValue(to);
        if (then != null)
        {
            fade.setOnFinished(new Then(then));
        }
        fade.play();
    }

    /** Scales {@code node} from {@code fromScale} to its size after {@code delay} ms: a mark showing up, a heart emptying. */
    static void pop(Node node, double fromScale, double delay)
    {
        node.setScaleX(fromScale);
        node.setScaleY(fromScale);
        ScaleTransition pop = new ScaleTransition(Duration.millis(POP_TIME), node);
        pop.setFromX(fromScale);
        pop.setFromY(fromScale);
        pop.setToX(1);
        pop.setToY(1);
        pop.setDelay(Duration.millis(delay));
        pop.setInterpolator(Interpolator.EASE_OUT);
        pop.play();
    }

    /** Shakes {@code node} sideways, at most {@code distance} each way, and puts it back: a wrong pick. */
    static void shake(Node node, double distance)
    {
        Timeline shake = new Timeline();
        for (int move = 0; move < SHAKE_MOVES.length; move++)
        {
            shake.getKeyFrames().add(new KeyFrame(Duration.millis(SHAKE_STEP * (move + 1)), new KeyValue(node.translateXProperty(), SHAKE_MOVES[move] * distance)));
        }
        shake.play();
    }

    /** Makes {@code node} swell and shrink until the returned animation is stopped: the odd cell, shown. */
    static Animation pulse(Node node)
    {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(PULSE_TIME), node);
        pulse.setFromX(1);
        pulse.setFromY(1);
        pulse.setToX(PULSE_SCALE);
        pulse.setToY(PULSE_SCALE);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setInterpolator(Interpolator.EASE_BOTH);
        pulse.play();
        return pulse;
    }

    /** Runs {@code action} once, {@code millis} ms from now. Stop the returned pause to call it off. */
    static PauseTransition after(double millis, Runnable action)
    {
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(new Then(action));
        pause.play();
        return pause;
    }

    /** Runs a Runnable when an animation ends. */
    private static final class Then implements EventHandler<ActionEvent>
    {
        private final Runnable action;

        Then(Runnable action)
        {
            this.action = action;
        }

        @Override
        public void handle(ActionEvent event)
        {
            action.run();
        }
    }
}
