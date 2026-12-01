# AGENTS.md

Instructions for AI coding agents working on this repository.

**Start every session by reading [README.md](README.md)**: what the game is, its rules, controls and settings, and
how it is built and released.

ColorDetectorFX is a color perception game for one player (every grid has one cell in a slightly different color; find
it, level after level, while the difference shrinks), written in Java 25 with JavaFX 27: one screen, overlays on top
of it, no other dependencies.

## Build and run

- `mvn javafx:run` starts the game.
- `mvn -DskipTests package` builds the runnable jar `target/ColorDetectorFX.jar`.
- There are no automated tests.
- A game started with `mvn javafx:run` loads its classes from `target/classes`, so rebuilding into `target/` (above
  all `mvn clean`) while it's open crashes it. For compile checks, build into another folder:
  `mvn -q -DskipTests -Dcolordetector.buildDir=<another folder> compile`.
- `Main` must stay a plain class that calls `Application.launch(ColorDetectorApp.class)`. If the jar's main class
  extends `Application`, `java -jar` and the packaged apps fail with "JavaFX runtime components are missing".

## Code map

All code is under `src/main/java/com/numankaraaslan/colordetector/`.

| Where | What |
| --- | --- |
| `game/GameSettings` | The options of a game, with their ranges and defaults, and the grid size of every level. |
| `game/ColorModel` | RGB, HSB, OKLab: the unit of the difference, the range and default of the first difference, the difference of the last level (`last`), and how long the curve holds up (`hold`). |
| `game/Difficulty` | The difference of every level: the curve to tune. |
| `game/ColorMaker` | The two colors of a grid: the range of the base colors (comfortable on level 1, wider level by level), and how each model makes the odd color. |
| `game/Rgb`, `Oklab` | A screen color, and the conversions (HSB to RGB, RGB to and from OKLab). |
| `game/Game` | One game: the level, the lives, the hints, the grid being played and the part of it still in play, the status; picking a cell, hints, the time running out, giving up. |
| `game/Round`, `ColorPair`, `Pick`, `GameStatus` | Small value types: a grid, its two colors, what a pick did, where a game stands. |
| `ui/ColorDetectorApp` | The JavaFX application: the window, the stylesheets, F11. |
| `ui/GameScreen` | The one screen and its controller: layout, game flow, pausing, the keys (Esc, Enter in the menu), overlays. |
| `ui/GridView`, `Ring` | The grid: the cells, the mouse (picks, the hover ring), the crosses of wrong picks and the rings of the odd cell. Gap, corner and ring sizes. |
| `ui/Countdown`, `TimeCard`, `LivesView`, `StatusCard`, `SwatchPair` | The time of a grid, the hearts, the status, the two colors of a grid side by side. |
| `ui/MenuPanel`, `HowToPanel`, `Dialogs`, `Stepper`, `Choice` | The overlays and their controls. |
| `ui/OverlayLayer`, `Overlay` | The stack of overlays. It tells the screen when it changes, so the screen can pause the game. |
| `ui/FitPane`, `Scrolling`, `Animations`, `Confetti`, `Ui`, `Texts`, `Icons` | Scaling, scroll panes, animations, the confetti of a win, small helpers, texts, the heart. |
| `src/main/resources/.../css/app.css` | The colors of both themes; buttons, check boxes, scroll bars, overlays. |
| `src/main/resources/.../css/game.css` | Cards, the rings and crosses of the grid, hearts, the time bar, swatches, menu, how to play. |
| `src/main/resources/.../images/colordetectorfx-icon.png`, `packaging/colordetectorfx-icon.ico` | The app icon (a 3 × 3 grid with one lighter cell in the game's green found ring): the PNG, 512 × 512, is the window icon and the macOS and Linux app icon, the ICO the Windows exe icon. Without them, the default Java icon is used. |

## Java conventions

- No `var`: always write the type.
- No method references (`::`) and no lambdas: use anonymous or named inner classes. A single-line stream operation is
  the only exception.
- No fully qualified class names: use imports.
- One statement per line: don't break a statement across lines.
- No inline styles (`setStyle`): colors, fonts and effects go in the CSS files. Sizes the layout computes with (grid
  side, gap and ring shares, column widths) are constants in the Java classes. The only colors set in code are the
  colors of the game itself (see below).
- Braces on their own lines, 4 spaces. Match the formatting of the file you edit.

## Rules not to break

- The `game` package never uses JavaFX. Its colors are `Rgb`; `Ui.color` turns them into JavaFX colors.
- The screen changes the game only through `Game`: `pick`, `hint`, `timeUp` and `giveUp`.
- A hint hides the half of the part still in play that doesn't hold the odd cell (`Game.hint`). `Game` keeps what's in
  play and ignores picks of hidden cells (`Pick.IGNORED`); `GridView.hide` makes them disappear and the hover ring skips
  them. Hints are counted for the whole game; every new grid starts whole. With no hints in the settings, the Hint
  button isn't shown.
- The view knows where the odd cell is (it has to paint it), so it must never give it away. The odd cell is a
  rectangle made like all the others, with no style class, effect, tooltip, mouse pointer or hover effect of its own:
  only its fill differs. Nothing may cover, tint, shade or fade cells in play: no effects or opacity on the grid or its
  parents while a game is on. The hover ring and the other rings lie around a cell, never on it. The odd cell is ringed
  only once it's found or shown (time up, game lost, given up).
- The fills of the cells, the swatch halves and the confetti are the colors of the game, set in code (`setFill`).
  Author stylesheets beat setters in JavaFX, so never give a cell a style class, and never set `-fx-fill` on the swatch
  halves or the confetti. Every other color is a looked-up color, defined on `.root` (light) and again on
  `.root.theme-dark` (dark mode) in `app.css`; new colors go in both.
- Every model ends at its own last difference (`ColorModel.last`: OKLab 1, RGB 9, HSB 2.5), chosen so the last level
  is about equally hard in all three: at the edge of what sharp eyes can see, not beyond it.
- In RGB, the difference of every level is a whole number at least one smaller than the one before, ending at its last
  difference. That needs a first difference of at least the number of levels plus 8: `GameSettings.levelsFit` checks
  it, and the menu explains it and disables New game otherwise. HSB and OKLab differences may have decimals.
- The difficulty lives in a few places: the curve in `Difficulty`, the range and default of the first difference, the
  last difference and the shape of the curve (`hold`) per model in `ColorModel`, the base colors in `ColorMaker`, the grid's gaps and corners in `GridView`, the delays between
  grids in `GameScreen`.
- The game is paused whenever an overlay is open during a game: `OverlayLayer` tells `GameScreen`, which holds the
  `Countdown` and covers the grid (`updatePause`), so the grid can't be studied with the clock stopped. A new overlay
  gets this for free.
- Cells can only be picked while `GameScreen.canPick()`: a game is on, its grid is on the screen (not between a found
  cell and the next grid) and no overlay is open. A wrong cell costs a life once: picking it again does nothing.
- The game is played with the mouse only: a press of the main button picks a cell. The only keys are Esc (opens and
  closes the overlays), Enter in the menu (Continue or New game) and F11 (full screen, in `ColorDetectorApp`).
  `GameScreen` handles Esc and Enter in a scene event filter, once per press (holding them doesn't repeat). Buttons
  and check boxes are made with `Ui` and never take the focus, so Space or Enter can't press one by accident.
- The screen doesn't instruct the player: the status card only reports where the game stands and what just happened,
  and the rules live in How to play.
- The screen is laid out on a fixed 1920×1080 canvas that `FitPane` scales to the window, so all sizes are canvas
  pixels. The grid always takes the same room (`GameScreen.GRID_SIDE`): more cells means smaller cells.
- Big text is a requirement: body text 24px on the canvas, nothing under 18px, and high contrast in both themes.

## Docs

- When the rules, controls or settings change, update README.md and the How to play text in `HowToPanel`.
