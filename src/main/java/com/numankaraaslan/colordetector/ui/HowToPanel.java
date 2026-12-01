package com.numankaraaslan.colordetector.ui;

import com.numankaraaslan.colordetector.game.ColorPair;
import com.numankaraaslan.colordetector.game.Rgb;
import com.numankaraaslan.colordetector.game.Round;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The How to play overlay: the goal, playing, two example grids, the difference, the colors, the grid, lives and time,
 * hints, and the controls. Keep it in line with the README when the rules, the settings or the controls change.
 */
final class HowToPanel extends VBox
{
    private static final double WIDTH = 1160;
    private static final double TEXT_HEIGHT = 760;
    private static final double EXAMPLE_SIDE = 220;
    private static final int EXAMPLE_SIZE = 5;
    private static final double KEY_COLUMN = 240;

    HowToPanel(Runnable close)
    {
        super(18);
        getStyleClass().addAll("dialog", "help-panel");
        setPrefWidth(WIDTH);
        VBox text = new VBox(12);
        text.getStyleClass().add("help-text");
        addGoal(text);
        addPlaying(text);
        addExamples(text);
        addDifference(text);
        addColors(text);
        addGrid(text);
        addLivesAndTime(text);
        addHints(text);
        addControls(text);
        ScrollPane scroll = Scrolling.vertical(text, "help-scroll");
        scroll.setPrefViewportHeight(TEXT_HEIGHT);
        Button closeButton = Ui.button("Close", close);
        closeButton.getStyleClass().add("btn-primary");
        HBox bottom = new HBox(closeButton);
        bottom.setAlignment(Pos.CENTER);
        getChildren().addAll(Ui.label("How to play", "dialog-title"), scroll, bottom);
    }

    private static void addGoal(VBox text)
    {
        text.getChildren().add(heading("The goal"));
        text.getChildren().add(paragraph("Every grid has one cell whose color is a little off. Find it and click it! Every level the difference gets smaller, until on the last level it's at the edge of what sharp eyes can see. How far can you get?"));
    }

    private static void addPlaying(VBox text)
    {
        text.getChildren().add(heading("Playing"));
        text.getChildren().add(bullet("Click the odd cell: a green ring shows you found it, and the next level comes, with new colors."));
        text.getChildren().add(bullet("Click another cell and it gets a cross, and you lose a life. The grid stays: look again."));
        text.getChildren().add(bullet("With a timer, the time of a grid runs down on the left. When it runs out, you lose a life, a red ring shows the odd cell, and the level starts over with new colors."));
        text.getChildren().add(bullet("The game is over when your last life is gone. Give up ends it at once and shows the odd cell."));
    }

    /** Two RGB grids with the default first difference, their odd cells ringed: an easy first level and a hard late one. */
    private static void addExamples(VBox text)
    {
        Rgb blue = new Rgb(74, 123, 208);
        Round easy = new Round(1, EXAMPLE_SIZE, 7, new ColorPair(blue, new Rgb(114, 83, 248)), 120);
        Round hard = new Round(30, EXAMPLE_SIZE, 18, new ColorPair(blue, new Rgb(77, 120, 211)), 9);
        HBox examples = new HBox(48, example(easy, "RGB, level 1: difference 120, red +40, green −40, blue +40. Easy."), example(hard, "RGB, level 30: difference 9, red +3, green −3, blue +3. The last level: look closely!"));
        examples.setAlignment(Pos.TOP_CENTER);
        text.getChildren().add(heading("Two examples"));
        text.getChildren().add(examples);
    }

    private static VBox example(Round round, String caption)
    {
        GridView grid = new GridView(EXAMPLE_SIDE, null);
        grid.show(round);
        grid.markFound(round.oddCell(), false);
        Label label = Ui.wrapped(caption, "help-body");
        VBox example = new VBox(10, grid, label);
        example.setAlignment(Pos.TOP_CENTER);
        Ui.fixWidth(example, 2 * EXAMPLE_SIDE);
        return example;
    }

    private static void addDifference(VBox text)
    {
        text.getChildren().add(heading("The difference"));
        text.getChildren().add(paragraph("The card on the left shows how far the odd color is from the others. It starts at the first difference of the menu, gets smaller by about the same share every level, since the eye judges a change next to the colors, not in numbers. On the last level it's at the edge of what sharp eyes can see: 1 in OKLab, 9 in RGB, 2.5 in HSB. Those look about as hard, since the three count in different units."));
    }

    private static void addColors(VBox text)
    {
        text.getChildren().add(heading("The colors"));
        text.getChildren().add(paragraph("The colors of every grid are random, but they get harder over the game: the first levels get comfortable colors, and level by level darker, paler, grayer and more vivid ones join in. How the odd one differs is up to the colors setting of the menu, OKLab at first:"));
        text.getChildren().add(bullet("RGB: the red, green and blue values (0 to 255) of the odd cell are each a little higher or lower. The difference is the sum of the three changes: 120 is about 40 each, and 9, on the last level, is 3 each. Grids that would look much easier or harder than usual for their number are skipped."));
        text.getChildren().add(bullet("HSB: the odd cell differs in one of hue (in degrees), saturation or brightness (in percent), picked at random for every grid. The least predictable of the three: the same number looks about twice as big as a brightness change as it does as a hue or saturation change, and bigger on some colors than on others."));
        text.getChildren().add(bullet("OKLab: the two colors are a set distance apart in OKLab, a color space made so that equal distances look about equally different, whatever the colors. So the grids of a level are all about as hard. The difference is that distance times 100: most people stop seeing it at about 2, and the last level is 1."));
        text.getChildren().add(paragraph("The Last grid card on the right shows the two colors of the grid you just finished, side by side."));
    }

    private static void addGrid(VBox text)
    {
        text.getChildren().add(heading("The grid"));
        text.getChildren().add(paragraph("The grid always takes the same room, so more cells means smaller cells. It starts at the grid size of the menu: 7 × 7 at first. With Grows up to ticked, it gets one more cell per side every level, up to the size next to it."));
    }

    private static void addLivesAndTime(VBox text)
    {
        text.getChildren().add(heading("Lives and time"));
        text.getChildren().add(paragraph("Every wrong cell costs a life, and so does every grid whose time runs out. Lives carry over from level to level. The timer is off at first: set the seconds per grid in the menu."));
        text.getChildren().add(paragraph("While the menu, How to play or a question is open, the game is paused: the time stops and the grid is hidden."));
        text.getChildren().add(heading("Winning"));
        text.getChildren().add(paragraph("Find the odd cell of the last level and you win. Win or lose, the menu comes up for the next game."));
    }

    private static void addHints(VBox text)
    {
        text.getChildren().add(heading("Hints"));
        text.getChildren().add(paragraph("Stuck? Hint cuts the grid in two, across its longer side, and hides the half without the odd cell. Every next hint halves what's left: three hints narrow a 7 × 7 grid down to 3 to 8 cells. Hidden cells can't be picked."));
        text.getChildren().add(paragraph("You get 3 hints for the whole game at first; set 0 to 10 in the menu. They carry over from level to level, and every new grid starts whole again. A win or a loss says how many you used."));
    }

    private static void addControls(VBox text)
    {
        text.getChildren().add(heading("Mouse, buttons and keys"));
        GridPane grid = new GridPane();
        grid.setHgap(24);
        grid.setVgap(10);
        ColumnConstraints textColumn = new ColumnConstraints();
        textColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().add(new ColumnConstraints(KEY_COLUMN));
        grid.getColumnConstraints().add(textColumn);
        int row = 0;
        row = addKey(grid, row, "Click", "Picks the cell.");
        row = addKey(grid, row, "Hint", "Hides the half of the grid without the odd cell.");
        row = addKey(grid, row, "Give up", "Ends the game and shows the odd cell.");
        row = addKey(grid, row, "Menu · Esc", "The settings and a new game. Esc closes it again.");
        addKey(grid, row, "F11", "Full screen on and off.");
        text.getChildren().add(grid);
    }

    private static int addKey(GridPane grid, int row, String key, String action)
    {
        grid.add(Ui.label(key, "help-key"), 0, row);
        grid.add(Ui.wrapped(action, "help-body"), 1, row);
        return row + 1;
    }

    private static Label heading(String text)
    {
        return Ui.label(text, "help-heading");
    }

    private static Label paragraph(String text)
    {
        return Ui.wrapped(text, "help-body");
    }

    /** A bullet point whose text wraps past the bullet. */
    private static HBox bullet(String text)
    {
        Label dot = Ui.label("•", "help-body");
        dot.setMinWidth(26);
        Label body = Ui.wrapped(text, "help-body");
        HBox.setHgrow(body, Priority.ALWAYS);
        HBox line = new HBox(4, dot, body);
        line.setAlignment(Pos.TOP_LEFT);
        return line;
    }
}
