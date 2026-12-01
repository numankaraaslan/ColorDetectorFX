package com.numankaraaslan.colordetector.ui;

import com.numankaraaslan.colordetector.game.ColorModel;
import com.numankaraaslan.colordetector.game.Game;
import com.numankaraaslan.colordetector.game.GameSettings;
import com.numankaraaslan.colordetector.game.GameStatus;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The menu overlay. It is the first thing shown when the game starts, it comes up after a win or a loss, and the Menu
 * button (or Esc) opens it any time.
 *
 * <p>At the top it shows how far a game that just ended got, or where the current game stands. Below that come the
 * settings of the next game in two columns, the colors, the levels and the time on the left, the grid, the lives and the
 * hints on the right (Defaults, next to their title, puts them all back), then the buttons New game, Continue, How to
 * play and Quit, and dark mode. Settings changes go to the screen at once, but only the next new game uses them: Continue
 * returns to the current game unchanged.</p>
 */
final class MenuPanel extends VBox
{
    private static final double WIDTH = 1460;
    /** Wide enough for "Seconds per grid", also in wider fonts. */
    private static final double LABEL_COLUMN = 240;
    /** Wide enough for a stepper with its outer buttons, and for the choice of colors. */
    private static final double CONTROL_COLUMN = 380;
    /** The room between the two halves of the form. */
    private static final double MIDDLE_COLUMN = 30;
    /** The steps of the outer buttons, for the wide ranges. */
    private static final int DIFFERENCE_STEP = 10;
    private static final int LEVEL_STEP = 5;
    private static final int GRID_STEP = 5;
    private static final int SECONDS_STEP = 5;
    /** The color models, in the order of the choice. */
    private static final ColorModel[] MODELS = ColorModel.values();

    /** What the controls of the menu do. */
    private enum Action
    {
        MODEL, SETTINGS, DEFAULTS, DARK_MODE, NEW_GAME, CONTINUE, HELP, QUIT
    }

    private final GameScreen screen;
    private final Choice model;
    private final Stepper first;
    private final Stepper levels;
    private final Stepper lives;
    private final Stepper hints;
    private final Stepper gridSize;
    private final CheckBox growing;
    private final Stepper largest;
    private final Stepper seconds;
    private final CheckBox darkMode;
    private final Label warning = Ui.wrapped("", "menu-warning");
    private final Button defaults;
    private final Button newGame;

    /**
     * @param screen   the game screen, which carries out the buttons
     * @param settings the settings to show (those of the next game)
     * @param dark     whether dark mode is on
     * @param game     the current game, or null before the first one
     */
    MenuPanel(GameScreen screen, GameSettings settings, boolean dark, Game game)
    {
        super(14);
        this.screen = screen;
        getStyleClass().addAll("dialog", "menu-panel");
        setAlignment(Pos.TOP_CENTER);
        setPrefWidth(WIDTH);
        String[] names = new String[MODELS.length];
        for (int index = 0; index < MODELS.length; index++)
        {
            names[index] = Texts.modelName(MODELS[index]);
        }
        model = new Choice(names, settings.model().ordinal());
        model.setOnChange(new Do(Action.MODEL));
        first = stepper(settings.model().minFirst(), settings.model().maxFirst(), settings.firstDifference(), DIFFERENCE_STEP, null);
        levels = stepper(GameSettings.MIN_LEVELS, GameSettings.MAX_LEVELS, settings.levels(), LEVEL_STEP, null);
        lives = stepper(GameSettings.MIN_LIVES, GameSettings.MAX_LIVES, settings.lives(), 0, null);
        hints = stepper(0, GameSettings.MAX_HINTS, settings.hints(), 0, "Off");
        gridSize = stepper(GameSettings.MIN_GRID, GameSettings.MAX_GRID, settings.gridSize(), 0, null);
        growing = Ui.checkBox("Grows up to", settings.growing(), new Do(Action.SETTINGS));
        largest = stepper(GameSettings.MIN_LARGEST, GameSettings.MAX_LARGEST, settings.largestGrid(), GRID_STEP, null);
        seconds = stepper(0, GameSettings.MAX_SECONDS, settings.seconds(), SECONDS_STEP, "Off");
        darkMode = Ui.checkBox("Dark mode", dark, new Do(Action.DARK_MODE));
        defaults = Ui.button("Defaults", new Do(Action.DEFAULTS));
        defaults.getStyleClass().add("btn-small");
        newGame = Ui.button("New game", new Do(Action.NEW_GAME));
        newGame.getStyleClass().add("btn-primary");
        getChildren().add(header(game));
        getChildren().add(Ui.separator());
        getChildren().add(formTitle());
        getChildren().add(form());
        getChildren().add(warning);
        getChildren().add(Ui.separator());
        getChildren().add(buttons(game));
        getChildren().add(footer());
        refresh(settings);
    }

    private Stepper stepper(int min, int max, int value, int bigStep, String zeroText)
    {
        Stepper stepper = new Stepper(min, max, value, bigStep, zeroText);
        stepper.setOnChange(new Do(Action.SETTINGS));
        return stepper;
    }

    /** The title: the result of a finished game (how far it got), or the name of the game and where it stands. */
    private static VBox header(Game game)
    {
        VBox header = new VBox(6);
        header.setAlignment(Pos.CENTER);
        if (game == null || !game.isOver())
        {
            String line = game == null ? "Every grid hides one cell in a slightly different color. Spot it!" : "Game in progress: level " + game.level() + " of " + game.settings().levels() + ".";
            header.getChildren().addAll(Ui.label("ColorDetectorFX", "menu-title"), Ui.label(line, "menu-subtitle"));
            return header;
        }
        String reached = "level " + game.level() + " of " + game.settings().levels() + ".";
        String title = "You gave up";
        String tone = "result-gave-up";
        String line = "You gave up on " + reached;
        if (game.status() == GameStatus.WON)
        {
            title = "You did it!";
            tone = "result-won";
            line = "You found all " + game.settings().levels() + " odd ones.";
        }
        else if (game.status() == GameStatus.LOST)
        {
            title = "Game over";
            tone = "result-lost";
            line = "You reached " + reached;
        }
        header.getChildren().addAll(Ui.label(title, "menu-title", tone), Ui.label(line, "menu-subtitle"));
        return header;
    }

    /** "Next game" in the middle, and Defaults on the right. */
    private StackPane formTitle()
    {
        StackPane title = new StackPane(Ui.label("Next game", "section-title"), defaults);
        StackPane.setAlignment(defaults, Pos.CENTER_RIGHT);
        return title;
    }

    /**
     * The settings: the colors, the levels and the time on the left, the grid, the lives and the hints on the right. "Grows
     * up to" is the check box of a growing grid, with its largest size next to it.
     */
    private GridPane form()
    {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("menu-form");
        grid.setHgap(18);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.getColumnConstraints().add(new ColumnConstraints(LABEL_COLUMN));
        grid.getColumnConstraints().add(new ColumnConstraints(CONTROL_COLUMN));
        grid.getColumnConstraints().add(new ColumnConstraints(MIDDLE_COLUMN));
        grid.getColumnConstraints().add(new ColumnConstraints(LABEL_COLUMN));
        grid.getColumnConstraints().add(new ColumnConstraints(CONTROL_COLUMN));
        grid.add(Ui.label("Colors", "form-label"), 0, 0);
        grid.add(model, 1, 0);
        grid.add(Ui.label("First difference", "form-label"), 0, 1);
        grid.add(first, 1, 1);
        grid.add(Ui.label("Levels", "form-label"), 0, 2);
        grid.add(levels, 1, 2);
        grid.add(Ui.label("Seconds per grid", "form-label"), 0, 3);
        grid.add(seconds, 1, 3);
        grid.add(Ui.label("Grid size", "form-label"), 3, 0);
        grid.add(gridSize, 4, 0);
        grid.add(growing, 3, 1);
        grid.add(largest, 4, 1);
        grid.add(Ui.label("Lives", "form-label"), 3, 2);
        grid.add(lives, 4, 2);
        grid.add(Ui.label("Hints", "form-label"), 3, 3);
        grid.add(hints, 4, 3);
        return grid;
    }

    private HBox buttons(Game game)
    {
        boolean over = game != null && game.isOver();
        Button resume = Ui.button(over ? "Show board" : "Continue", new Do(Action.CONTINUE));
        resume.setDisable(game == null);
        Button help = Ui.button("How to play", new Do(Action.HELP));
        Button quit = Ui.button("Quit", new Do(Action.QUIT));
        HBox row = new HBox(16, newGame, resume, help, quit);
        row.setAlignment(Pos.CENTER);
        return row;
    }

    private HBox footer()
    {
        HBox footer = new HBox(darkMode, Ui.hGrow(), Ui.label("Version " + ColorDetectorApp.VERSION, "version-text"));
        footer.setAlignment(Pos.CENTER_LEFT);
        return footer;
    }

    /** Updates the menu for new settings. When a game can't start with them, the warning says why and New game is disabled. */
    private void refresh(GameSettings settings)
    {
        String problem = problem(settings);
        warning.setText(problem == null ? "" : problem);
        Ui.show(warning, problem != null);
        newGame.setDisable(problem != null);
        defaults.setDisable(settings.equals(GameSettings.DEFAULT));
        largest.setDisable(!settings.growing());
    }

    /** Why no game can start with these settings, or null when one can. */
    private static String problem(GameSettings settings)
    {
        if (!settings.levelsFit())
        {
            return "In RGB every level must be harder than the one before, in whole steps down to " + Texts.difference(settings.model().last()) + ", so " + settings.levels() + " levels need a first difference of at least " + settings.smallestFirst() + ". Raise the first difference or use fewer levels.";
        }
        if (!settings.gridsFit())
        {
            return "A growing grid can't end smaller than it starts: make Grows up to at least " + settings.gridSize() + ", or the grid size smaller.";
        }
        return null;
    }

    /** Another color model: the first difference starts over at the default of that model, since each has its own unit. */
    private void modelChanged()
    {
        ColorModel chosen = MODELS[model.selected()];
        first.reset(chosen.minFirst(), chosen.maxFirst(), chosen.defaultFirst());
        settingsChanged();
    }

    /** Puts every setting of the next game back to its default. Dark mode stays as it is. */
    private void restoreDefaults()
    {
        GameSettings settings = GameSettings.DEFAULT;
        model.setSelected(settings.model().ordinal());
        first.reset(settings.model().minFirst(), settings.model().maxFirst(), settings.firstDifference());
        levels.setValue(settings.levels());
        seconds.setValue(settings.seconds());
        gridSize.setValue(settings.gridSize());
        growing.setSelected(settings.growing());
        largest.setValue(settings.largestGrid());
        lives.setValue(settings.lives());
        hints.setValue(settings.hints());
        settingsChanged();
    }

    private void settingsChanged()
    {
        GameSettings settings = new GameSettings(MODELS[model.selected()], first.value(), levels.value(), lives.value(), hints.value(), gridSize.value(), growing.isSelected(), largest.value(), seconds.value());
        screen.setNextSettings(settings);
        refresh(settings);
    }

    /** Carries out one action of the menu. */
    private final class Do implements Runnable
    {
        private final Action action;

        Do(Action action)
        {
            this.action = action;
        }

        @Override
        public void run()
        {
            switch (action)
            {
                case MODEL:
                    modelChanged();
                    break;
                case SETTINGS:
                    settingsChanged();
                    break;
                case DEFAULTS:
                    restoreDefaults();
                    break;
                case DARK_MODE:
                    screen.setDarkMode(darkMode.isSelected());
                    break;
                case NEW_GAME:
                    screen.newGame();
                    break;
                case CONTINUE:
                    screen.closeMenu();
                    break;
                case HELP:
                    screen.openHelp();
                    break;
                case QUIT:
                    Platform.exit();
                    break;
                default:
                    break;
            }
        }
    }
}
