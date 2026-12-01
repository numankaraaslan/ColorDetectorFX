package com.numankaraaslan.colordetector.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/**
 * A number between a minimum and a maximum, with big minus and plus buttons. For a wide range it also gets a second
 * pair outside them that steps further ("−5" and "+5"). A stepper without that pair leaves its places empty, so the
 * numbers of steppers stacked in a form line up. A stepper may show a word instead of 0 ("Off").
 */
final class Stepper extends HBox
{
    private static final double BUTTON_SIZE = 56;
    private static final double VALUE_WIDTH = 80;

    private final Label valueLabel = Ui.label("", "stepper-value");
    private final Button minus;
    private final Button plus;
    private final Button bigMinus;
    private final Button bigPlus;
    private final String zeroText;
    private int min;
    private int max;
    private int value;
    private Runnable onChange;

    /**
     * @param min      the smallest value
     * @param max      the largest value
     * @param value    the starting value (kept between min and max)
     * @param bigStep  the step of the outer buttons ("−5" and "+5" for 5), or 0 for no outer buttons
     * @param zeroText what to show for 0, or null to show the number
     */
    Stepper(int min, int max, int value, int bigStep, String zeroText)
    {
        super(8);
        this.min = min;
        this.max = max;
        this.value = Math.max(min, Math.min(max, value));
        this.zeroText = zeroText;
        getStyleClass().add("stepper");
        setAlignment(Pos.CENTER_LEFT);
        minus = stepButton("−", -1, false);
        plus = stepButton("+", 1, false);
        Ui.fixWidth(valueLabel, VALUE_WIDTH);
        valueLabel.setAlignment(Pos.CENTER);
        if (bigStep > 0)
        {
            bigMinus = stepButton("−" + bigStep, -bigStep, true);
            bigPlus = stepButton("+" + bigStep, bigStep, true);
            getChildren().addAll(bigMinus, minus, valueLabel, plus, bigPlus);
        }
        else
        {
            bigMinus = null;
            bigPlus = null;
            getChildren().addAll(emptyPlace(), minus, valueLabel, plus, emptyPlace());
        }
        update();
    }

    int value()
    {
        return value;
    }

    /** Called after the player changed the number. */
    void setOnChange(Runnable onChange)
    {
        this.onChange = onChange;
    }

    /** Shows another value (kept within the limits), without calling onChange. */
    void setValue(int newValue)
    {
        value = Math.max(min, Math.min(max, newValue));
        update();
    }

    /** Gives the stepper new limits and a new value (kept within them), without calling onChange. */
    void reset(int newMin, int newMax, int newValue)
    {
        min = newMin;
        max = newMax;
        value = Math.max(min, Math.min(max, newValue));
        update();
    }

    private Button stepButton(String text, int delta, boolean big)
    {
        Button button = Ui.button(text, new Step(delta));
        button.getStyleClass().add("stepper-button");
        if (big)
        {
            button.getStyleClass().add("stepper-big");
        }
        Ui.fixSize(button, BUTTON_SIZE, BUTTON_SIZE);
        return button;
    }

    /** The empty place of a missing outer button. */
    private static Region emptyPlace()
    {
        Region place = new Region();
        Ui.fixSize(place, BUTTON_SIZE, BUTTON_SIZE);
        return place;
    }

    /** Changes the number by {@code delta}, stopping at the minimum and the maximum: 58 + 5 gives 60 when 60 is the most. */
    private void step(int delta)
    {
        int next = Math.max(min, Math.min(max, value + delta));
        if (next == value)
        {
            return;
        }
        value = next;
        update();
        if (onChange != null)
        {
            onChange.run();
        }
    }

    private void update()
    {
        valueLabel.setText(value == 0 && zeroText != null ? zeroText : String.valueOf(value));
        minus.setDisable(value <= min);
        plus.setDisable(value >= max);
        if (bigMinus != null)
        {
            bigMinus.setDisable(value <= min);
            bigPlus.setDisable(value >= max);
        }
    }

    /** A press of one of the buttons. */
    private final class Step implements Runnable
    {
        private final int delta;

        Step(int delta)
        {
            this.delta = delta;
        }

        @Override
        public void run()
        {
            step(delta);
        }
    }
}
