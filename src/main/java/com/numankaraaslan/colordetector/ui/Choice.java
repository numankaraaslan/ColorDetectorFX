package com.numankaraaslan.colordetector.ui;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

/** One option out of a few, as a row of buttons: the chosen one is highlighted ({@code :selected} in game.css). */
final class Choice extends HBox
{
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");

    private final Button[] buttons;
    private int selected;
    private Runnable onChange;

    /**
     * @param labels   the text of every option
     * @param selected the option chosen at first
     */
    Choice(String[] labels, int selected)
    {
        super(8);
        getStyleClass().add("choice");
        setAlignment(Pos.CENTER_LEFT);
        buttons = new Button[labels.length];
        for (int index = 0; index < labels.length; index++)
        {
            buttons[index] = Ui.button(labels[index], new Select(index));
            buttons[index].getStyleClass().add("choice-button");
            getChildren().add(buttons[index]);
        }
        this.selected = selected;
        update();
    }

    /** The index of the chosen option. */
    int selected()
    {
        return selected;
    }

    /** Called after the player chose another option. */
    void setOnChange(Runnable onChange)
    {
        this.onChange = onChange;
    }

    /** Chooses another option, without calling onChange. */
    void setSelected(int index)
    {
        selected = index;
        update();
    }

    private void select(int index)
    {
        if (index == selected)
        {
            return;
        }
        selected = index;
        update();
        if (onChange != null)
        {
            onChange.run();
        }
    }

    private void update()
    {
        for (int index = 0; index < buttons.length; index++)
        {
            buttons[index].pseudoClassStateChanged(SELECTED, index == selected);
        }
    }

    /** A press of one of the options. */
    private final class Select implements Runnable
    {
        private final int index;

        Select(int index)
        {
            this.index = index;
        }

        @Override
        public void run()
        {
            select(index);
        }
    }
}
