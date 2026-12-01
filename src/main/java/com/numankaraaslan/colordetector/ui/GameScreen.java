package com.numankaraaslan.colordetector.ui;

import com.numankaraaslan.colordetector.game.Game;
import com.numankaraaslan.colordetector.game.GameSettings;
import com.numankaraaslan.colordetector.game.GameStatus;
import com.numankaraaslan.colordetector.game.Pick;
import com.numankaraaslan.colordetector.game.Rgb;
import com.numankaraaslan.colordetector.game.Round;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The one screen of the game: the status, the difference, the lives, the time, Hint and Give up on the left, the grid in the
 * middle, the colors of the last grid, the game summary and the How to play and Menu buttons on the right, the overlays
 * (menu, how to play, the question of Give up) on top, and above them all the confetti of a win.
 *
 * <p>It holds the current {@link Game}, turns clicks into picks, runs the time of a grid and redraws what
 * changed. Before the first game there is no game: the menu is open, and the grid and the cards behind it preview the
 * settings of the menu. While an overlay is open during a game, the game is paused: the time stops and the grid is
 * covered.</p>
 */
public final class GameScreen extends StackPane
{
    private static final double SIDE_WIDTH = 400;
    /** The width and height of the grid, whatever its number of cells. */
    private static final double GRID_SIDE = 920;
    /** The swatch of the Last grid card: the width of the card inside its padding. */
    private static final double SWATCH_WIDTH = 352;
    private static final double SWATCH_HEIGHT = 72;
    /** After the odd cell was found, the next grid comes this long later. */
    private static final double NEXT_DELAY = 600;
    /** After the time of a grid ran out, the next grid comes this long later; meanwhile the odd cell is shown. */
    private static final double TIME_UP_DELAY = 1500;
    /** After a win or a loss, the menu comes up this long later. */
    private static final double MENU_DELAY = 2200;
    /** The style class on the scene root that switches app.css to the dark colors. */
    private static final String DARK_THEME = "theme-dark";
    /** Keys that act once per press: holding one down doesn't repeat it (a held Esc would open and close the menu on and on). */
    private static final Set<KeyCode> NO_REPEAT = EnumSet.of(KeyCode.ENTER, KeyCode.ESCAPE);

    /** What the buttons, the questions and the timers of the screen do. */
    private enum Command
    {
        HINT, ASK_GIVE_UP, GIVE_UP, KEEP_PLAYING, HELP, CLOSE_HELP, MENU, OVERLAYS_CHANGED, TIME_UP, NEXT_GRID, MENU_AFTER_GAME
    }

    /** Why the screen is waiting for the next grid, if it is. */
    private enum Wait
    {
        NONE, FOUND, TIME_UP
    }

    private final Random random = new Random();
    private final OverlayLayer overlays = new OverlayLayer();
    private final Confetti confetti = new Confetti();
    private final GridView grid = new GridView(GRID_SIDE, this);
    private final StatusCard status = new StatusCard();
    private final Label differenceValue = Ui.label("", "big-value");
    private final Label differenceUnit = Ui.label("", "card-caption");
    private final LivesView lives = new LivesView();
    private final TimeCard time = new TimeCard();
    private final Countdown countdown = new Countdown(time, new Press(Command.TIME_UP));
    private final VBox lastCard = new VBox(10);
    private final Label lastLevel = Ui.wrapped("", "card-text");
    private final SwatchPair lastColors = new SwatchPair(SWATCH_WIDTH, SWATCH_HEIGHT);
    private final Label summary = Ui.wrapped("", "card-text");
    private final Button hintButton = Ui.button("Hint", new Press(Command.HINT));
    private final Button giveUpButton = Ui.button("Give up", new Press(Command.ASK_GIVE_UP));
    private final KeyFilter keys = new KeyFilter();
    /** The keys of NO_REPEAT that are held down now. */
    private final Set<KeyCode> held = EnumSet.noneOf(KeyCode.class);
    /** The colors of every grid of the game, for the confetti of a win. */
    private final List<Rgb> gameColors = new ArrayList<>();
    private GameSettings nextSettings = GameSettings.DEFAULT;
    private boolean darkMode;
    private Game game;
    /** The grid on the screen. Between a found cell and the next grid, the game is a grid ahead of it. */
    private Round shown;
    private Wait waiting = Wait.NONE;
    private PauseTransition nextTimer;
    private PauseTransition menuTimer;
    private Overlay menu;
    private Overlay help;
    private Overlay question;

    /** Builds the screen with a preview of the default settings and opens the menu, where the first game starts. */
    public GameScreen()
    {
        getStyleClass().add("screen");
        StackPane board = new StackPane(grid);
        board.getStyleClass().add("board");
        board.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane middle = new StackPane(board);
        HBox.setHgrow(middle, Priority.ALWAYS);
        HBox columns = new HBox(36, leftColumn(), middle, rightColumn());
        columns.setPadding(new Insets(32));
        getChildren().addAll(columns, overlays, confetti);
        overlays.setOnChange(new Press(Command.OVERLAYS_CHANGED));
        showPreview();
        sceneProperty().addListener(new SceneWatcher());
        openMenu();
    }

    private VBox leftColumn()
    {
        VBox differenceCard = Ui.card("Difference", differenceValue, differenceUnit);
        VBox livesCard = Ui.card("Lives", lives);
        hintButton.setMaxWidth(Double.MAX_VALUE);
        giveUpButton.setMaxWidth(Double.MAX_VALUE);
        // never cut short ("ColorDetec..."): with a wide system font the title may reach a little into the gap instead
        Label title = Ui.label("ColorDetectorFX", "app-title");
        title.setMinWidth(Region.USE_PREF_SIZE);
        VBox column = new VBox(18);
        column.getChildren().add(title);
        column.getChildren().add(status);
        column.getChildren().add(differenceCard);
        column.getChildren().add(livesCard);
        column.getChildren().add(time);
        column.getChildren().add(Ui.vGrow());
        column.getChildren().add(new VBox(12, hintButton, giveUpButton));
        Ui.fixWidth(column, SIDE_WIDTH);
        return column;
    }

    private VBox rightColumn()
    {
        lastCard.getStyleClass().add("card");
        lastCard.getChildren().addAll(Ui.label("Last grid", "card-title"), lastLevel, lastColors);
        Ui.show(lastCard, false);
        Button helpButton = Ui.button("How to play", new Press(Command.HELP));
        Button menuButton = Ui.button("Menu", new Press(Command.MENU));
        helpButton.setMaxWidth(Double.MAX_VALUE);
        menuButton.setMaxWidth(Double.MAX_VALUE);
        VBox buttons = new VBox(12, helpButton, menuButton);
        VBox column = new VBox(18, lastCard, Ui.card("This game", summary), Ui.vGrow(), buttons);
        Ui.fixWidth(column, SIDE_WIDTH);
        return column;
    }

    // ------------------------------------------------------------------ the game

    /** Starts a new game with the settings chosen in the menu, and closes the menu. */
    void newGame()
    {
        if (!nextSettings.isPlayable())
        {
            return;
        }
        stopMenuTimer();
        stopNextTimer();
        countdown.stop();
        confetti.stop();
        game = new Game(nextSettings, random);
        waiting = Wait.NONE;
        gameColors.clear();
        Ui.show(lastCard, false);
        showSettings(nextSettings);
        grid.setInteractive(true);
        showRound();
        closeMenu();
    }

    /** Before the first game: the grid and the cards preview the settings of the menu. */
    private void showPreview()
    {
        grid.showPreview(nextSettings.gridSize());
        showSettings(nextSettings);
        refresh();
    }

    /** What comes from the settings: the summary, the hearts, Hint (only with hints) and the time card (only in timed games). */
    private void showSettings(GameSettings settings)
    {
        summary.setText(Texts.summary(settings));
        lives.show(settings.lives(), settings.lives());
        Ui.show(hintButton, settings.hints() > 0);
        Ui.show(time, settings.timed());
        time.show(settings.seconds(), settings.seconds());
    }

    /** Shows the grid of the game, a new level or the same level in new colors, and starts its time. */
    private void showRound()
    {
        shown = game.round();
        gameColors.add(shown.colors().base());
        gameColors.add(shown.colors().odd());
        grid.show(shown);
        if (game.settings().timed())
        {
            countdown.start(game.settings().seconds());
        }
        refresh();
        updatePause();
    }

    private boolean isPlaying()
    {
        return game != null && game.status() == GameStatus.PLAYING;
    }

    /** True while a cell can be picked: a game is on, its grid is on the screen, and no overlay is open. */
    private boolean canPick()
    {
        return isPlaying() && waiting == Wait.NONE && overlays.isEmpty();
    }

    /** Picks the cell the player clicked. Does nothing while no cell can be picked. */
    void pick(int cell)
    {
        if (!canPick() || cell < 0 || cell >= shown.cells())
        {
            return;
        }
        Round round = shown;
        Pick result = game.pick(cell);
        if (result == Pick.HIT)
        {
            countdown.stop();
            grid.markFound(cell, true);
            showLastGrid(round);
            if (game.isOver())
            {
                finish();
            }
            else
            {
                waitForNext(Wait.FOUND, NEXT_DELAY);
            }
        }
        else if (result == Pick.MISS)
        {
            grid.markMiss(cell);
            lives.lose(game.lives());
            if (game.isOver())
            {
                grid.reveal(round.oddCell());
                showLastGrid(round);
                finish();
            }
        }
        refresh();
    }

    /** The time of the grid ran out: a life is lost, the odd cell is shown, and the level starts over in new colors. */
    private void timeUp()
    {
        if (!isPlaying() || waiting != Wait.NONE)
        {
            return;
        }
        Round round = shown;
        game.timeUp();
        grid.reveal(round.oddCell());
        lives.lose(game.lives());
        showLastGrid(round);
        if (game.isOver())
        {
            finish();
        }
        else
        {
            waitForNext(Wait.TIME_UP, TIME_UP_DELAY);
        }
        refresh();
    }

    /** Leaves the finished grid on the screen for a moment, then shows the next one. */
    private void waitForNext(Wait reason, double delay)
    {
        waiting = reason;
        grid.setInteractive(false);
        nextTimer = Animations.after(delay, new Press(Command.NEXT_GRID));
    }

    private void nextGrid()
    {
        nextTimer = null;
        waiting = Wait.NONE;
        if (isPlaying())
        {
            grid.setInteractive(true);
            showRound();
        }
    }

    /** Hint: hides the half of the grid in play that doesn't hold the odd cell. It doesn't ask: hints are there to be used. */
    private void useHint()
    {
        if (!canPick() || !game.canHint())
        {
            return;
        }
        game.hint();
        boolean[] outOfPlay = new boolean[shown.cells()];
        for (int cell = 0; cell < outOfPlay.length; cell++)
        {
            outOfPlay[cell] = game.isHidden(cell);
        }
        grid.hide(outOfPlay);
        refresh();
    }

    /** Give up: asks first, since it ends the game. */
    private void askGiveUp()
    {
        if (!canPick())
        {
            return;
        }
        question = overlays.show(Dialogs.question("Give up?", "The odd cell is shown, and this game ends.", "Give up", new Press(Command.GIVE_UP), "Keep playing", new Press(Command.KEEP_PLAYING)), new Press(Command.KEEP_PLAYING));
    }

    /** Gives up: shows the odd cell. The menu doesn't open by itself, the grid stays in view. */
    private void giveUp()
    {
        overlays.close(question);
        if (!isPlaying() || waiting != Wait.NONE)
        {
            return;
        }
        Round round = shown;
        game.giveUp();
        grid.reveal(round.oddCell());
        showLastGrid(round);
        finish();
    }

    /** Ends the game on the screen: stops the time and, after a win or a loss, opens the menu. A win rains confetti. */
    private void finish()
    {
        countdown.stop();
        stopNextTimer();
        waiting = Wait.NONE;
        grid.setInteractive(false);
        if (game.status() == GameStatus.WON)
        {
            confetti.rain(gameColors);
        }
        refresh();
        updatePause();
        if (game.status() != GameStatus.GAVE_UP)
        {
            menuTimer = Animations.after(MENU_DELAY, new Press(Command.MENU_AFTER_GAME));
        }
    }

    /** While an overlay is open during a game, the time stops and the grid is covered, so it can't be studied meanwhile. */
    private void updatePause()
    {
        boolean paused = !overlays.isEmpty();
        countdown.setPaused(paused);
        grid.setCovered(paused && isPlaying());
    }

    // ------------------------------------------------------------------ redrawing

    /** Enables what can be used now, and updates the status and the difference. */
    private void refresh()
    {
        boolean ready = isPlaying() && waiting == Wait.NONE;
        giveUpButton.setDisable(!ready);
        int hintsLeft = game == null ? nextSettings.hints() : game.hintsLeft();
        hintButton.setText(hintsLeft > 0 ? "Hint · " + hintsLeft + " left" : "No hints left");
        hintButton.setDisable(!ready || !game.canHint());
        refreshStatus();
        GameSettings settings = game == null ? nextSettings : game.settings();
        double difference = game == null ? settings.firstDifference() : shown.difference();
        differenceValue.setText(Texts.difference(difference));
        differenceUnit.setText(Texts.unit(settings.model()));
    }

    /** The status card only reports where the game stands and what just happened; it never tells the player what to do. */
    private void refreshStatus()
    {
        if (game == null)
        {
            status.show("Welcome!", null, null);
            return;
        }
        String of = " of " + game.settings().levels();
        String hints = Texts.withHints(game.hintsUsed());
        if (game.status() == GameStatus.WON)
        {
            status.show("You did it!", "status-good", "All " + game.settings().levels() + " levels, down to a difference of " + Texts.difference(game.settings().model().last()) + hints + ".");
        }
        else if (game.status() == GameStatus.LOST)
        {
            status.show("Game over", "status-bad", "You reached level " + game.level() + of + hints + ".");
        }
        else if (game.status() == GameStatus.GAVE_UP)
        {
            status.show("You gave up", null, "At level " + game.level() + of + hints + ".");
        }
        else if (waiting == Wait.FOUND)
        {
            status.show("Found it!", "status-good", "On to level " + game.level() + of + ".");
        }
        else if (waiting == Wait.TIME_UP)
        {
            status.show("Time's up!", "status-bad", "Level " + game.level() + " again, in new colors.");
        }
        else
        {
            status.show("Level " + game.level() + of, null, Texts.grid(shown.size()) + " grid");
        }
    }

    /** The Last grid card: the colors of a grid that was just found or shown. */
    private void showLastGrid(Round round)
    {
        lastLevel.setText("Level " + round.level() + " · difference " + Texts.difference(round.difference()));
        lastColors.show(round.colors());
        Ui.show(lastCard, true);
    }

    // ------------------------------------------------------------------ overlays

    /** Opens the menu (settings, new game). */
    void openMenu()
    {
        if (overlays.isOpen(menu))
        {
            return;
        }
        stopMenuTimer();
        menu = overlays.show(new MenuPanel(this, nextSettings, darkMode, game), null);
    }

    /** Continue: closes the menu, once there is a game to go back to. */
    void closeMenu()
    {
        if (game != null)
        {
            overlays.close(menu);
        }
    }

    /** Opens How to play, on top of whatever is open. */
    void openHelp()
    {
        if (!overlays.isOpen(help))
        {
            help = overlays.show(new HowToPanel(new Press(Command.CLOSE_HELP)), new Press(Command.CLOSE_HELP));
        }
    }

    /** Keeps the settings the menu shows for the next game. Before the first game, the screen previews them. */
    void setNextSettings(GameSettings settings)
    {
        nextSettings = settings;
        if (game == null)
        {
            showPreview();
        }
    }

    /** Switches the colors of the whole window between the light and the dark theme. */
    void setDarkMode(boolean on)
    {
        darkMode = on;
        Parent root = getScene() == null ? this : getScene().getRoot();
        root.getStyleClass().remove(DARK_THEME);
        if (on)
        {
            root.getStyleClass().add(DARK_THEME);
        }
    }

    private void menuAfterGame()
    {
        menuTimer = null;
        if (overlays.isEmpty())
        {
            openMenu();
        }
    }

    private void stopMenuTimer()
    {
        if (menuTimer != null)
        {
            menuTimer.stop();
            menuTimer = null;
        }
    }

    private void stopNextTimer()
    {
        if (nextTimer != null)
        {
            nextTimer.stop();
            nextTimer = null;
        }
    }

    // ------------------------------------------------------------------ keys

    /** Esc closes the topmost overlay, or opens the menu when none is open. */
    private void escape()
    {
        Overlay top = overlays.top();
        if (top == null)
        {
            openMenu();
        }
        else if (top == question)
        {
            overlays.close(question);
        }
        else if (top == help)
        {
            overlays.close(help);
        }
        else if (top == menu)
        {
            closeMenu();
        }
    }

    /**
     * Handles a key press; true if it was used. The game is played with the mouse: the only keys are Esc, which opens and
     * closes the overlays, and Enter in the menu. F11 belongs to the window (see {@link ColorDetectorApp}).
     */
    private boolean handleKey(KeyEvent event)
    {
        KeyCode code = event.getCode();
        if (NO_REPEAT.contains(code) && !held.add(code))
        {
            // held down: the system repeats the key, but only its first press counts
            return true;
        }
        if (code == KeyCode.ESCAPE)
        {
            escape();
            return true;
        }
        return code == KeyCode.ENTER && menuEnter();
    }

    /** Enter in the menu: Continue while a game is on, New game otherwise. False when the menu isn't on top. */
    private boolean menuEnter()
    {
        if (overlays.top() != menu)
        {
            return false;
        }
        if (isPlaying())
        {
            closeMenu();
        }
        else
        {
            newGame();
        }
        return true;
    }

    /** Runs a command of the screen. */
    private final class Press implements Runnable
    {
        private final Command command;

        Press(Command command)
        {
            this.command = command;
        }

        @Override
        public void run()
        {
            switch (command)
            {
                case HINT:
                    useHint();
                    break;
                case ASK_GIVE_UP:
                    askGiveUp();
                    break;
                case GIVE_UP:
                    giveUp();
                    break;
                case KEEP_PLAYING:
                    overlays.close(question);
                    break;
                case HELP:
                    openHelp();
                    break;
                case CLOSE_HELP:
                    overlays.close(help);
                    break;
                case MENU:
                    openMenu();
                    break;
                case OVERLAYS_CHANGED:
                    updatePause();
                    break;
                case TIME_UP:
                    timeUp();
                    break;
                case NEXT_GRID:
                    nextGrid();
                    break;
                case MENU_AFTER_GAME:
                    menuAfterGame();
                    break;
                default:
                    break;
            }
        }
    }

    /** Catches the keys for the whole window, before any control sees them. */
    private final class KeyFilter implements EventHandler<KeyEvent>
    {
        @Override
        public void handle(KeyEvent event)
        {
            if (event.getEventType() == KeyEvent.KEY_RELEASED)
            {
                held.remove(event.getCode());
            }
            else if (handleKey(event))
            {
                event.consume();
            }
        }
    }

    /** Installs the key filter on whatever scene shows the screen. */
    private final class SceneWatcher implements ChangeListener<Scene>
    {
        @Override
        public void changed(ObservableValue<? extends Scene> observable, Scene oldScene, Scene newScene)
        {
            if (oldScene != null)
            {
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, keys);
                oldScene.removeEventFilter(KeyEvent.KEY_RELEASED, keys);
            }
            if (newScene != null)
            {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, keys);
                newScene.addEventFilter(KeyEvent.KEY_RELEASED, keys);
            }
        }
    }
}
