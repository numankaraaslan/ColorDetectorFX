# ColorDetectorFX

A color perception game for one player, written in Java with JavaFX. Every grid is one color, except one cell whose
color is a little off. Spot it! Every level the difference gets smaller, until on the last level it's at the edge
of what sharp eyes can see.

## Screenshots

![The menu at start-up](screenshots/menu.png)

*The menu at start-up, with the settings of the next game.*

![An early level](screenshots/game.png)

*An early level: the odd cell is easy to spot.*

![A late level on a grown grid](screenshots/hard.png)

*A late level with the grid growing every level: more and smaller cells, and a much smaller difference.*

![A lost game](screenshots/game-over.png)

*Game over on a grown grid: a red ring shows the odd cell that was missed.*

![Dark mode](screenshots/dark-mode.png)

*Dark mode.*

## How to play

- Every grid has one odd cell, in a color a little off from all the others. Click it.
- Found it: a green ring shows it, and the next level comes, in new colors and with a smaller difference.
- A wrong cell gets a cross and costs a life. The grid stays, so look again. Clicking a crossed cell again does
  nothing.
- With a timer, every grid has a few seconds. When they run out, you lose a life, a red ring shows the odd cell, and
  the level starts over in new colors.
- Lives carry over from level to level. When the last one is gone, the game is over: the odd cell is shown, its colors
  go to the **Last grid** card, and the menu comes up.
- Stuck? **Hint** cuts the grid in two, across its longer side, and hides the half without the odd cell. Every next
  hint halves what's left. You get 3 hints for the whole game; every new grid starts whole again.
- **Give up** ends the game at once and shows the odd cell. It asks first.
- Find the odd cell of the last level to win. The result says how many hints you used.

On the left, the screen shows the level, the difference, your lives and the time left. On the right, the **Last grid**
card shows the two colors of the grid you just finished, side by side.

While the menu, How to play or a question is open, the game is paused: the time stops, and the grid is hidden.

The **How to play** button in the game explains it all again, with two example grids.

### Controls

| Action | Mouse | Keyboard |
| --- | --- | --- |
| Pick a cell | click it | |
| Hide the half of the grid without the odd cell | **Hint** | |
| Give up and show the odd cell | **Give up** | |
| Settings and a new game | **Menu** | Esc |
| Full screen | | F11 |

## Settings

The menu opens when the game starts, after every win or loss, and with the **Menu** button or Esc. Its settings are
used by the next **New game**; **Continue** goes back to the current game unchanged. In the menu, Enter means
**Continue** while a game is on, and **New game** otherwise. **Defaults**, next to the title of the settings, puts
them all back to the defaults below (dark mode stays as it is).

| Setting | Range | Default |
| --- | --- | --- |
| Colors | RGB, HSB, OKLab | OKLab |
| First difference | OKLab 10–40, RGB 20–300, HSB 10–90 | OKLab 30, RGB 120, HSB 60 |
| Levels | 5–60 | 30 |
| Seconds per grid | Off, 1–60 | Off |
| Grid size | 3–20 cells per side | 7 |
| Grows up to | off, or on up to 5–60 cells per side | off (up to 30) |
| Lives | 1–9 | 3 |
| Hints | Off, 1–10 | 3 |
| Dark mode | on / off | off |

The − and + buttons step by one; the wide ranges also have outer buttons that step by 5 or 10.

- **First difference**: the difference on level 1. It shrinks every level, down to the last difference of the colors
  on the last level (OKLab 1, RGB 9, HSB 2.5). Picking other colors sets it to the default of that model, since each
  model has its own unit.
- **Levels**: how many levels the game has. In RGB every level needs a smaller whole difference than the one before,
  down to 9, so the first difference must be at least the number of levels plus 8.
- **Seconds per grid**: the time for every grid. A level that starts over after its time ran out gets the full time
  again.
- **Grid size**: cells per side on level 1. The grid always takes the same room, so more cells means smaller cells.
- **Grows up to**: when ticked, the grid gets one more cell per side every level, up to the size next to it. This is
  the hard mode. That size can't be smaller than the grid size.
- **Hints**: how many hints you get for the whole game. With Off, the Hint button is gone.
- **Dark mode** switches the colors of the whole window. It isn't remembered between launches.

The whole screen scales with the window, so a bigger window means bigger text and cells. F11 makes it full screen.

## The difference

Every level's difference is smaller than the one before by about the same share (around a tenth with the defaults),
because the eye judges a change against the colors, not in numbers: 40 to 36 feels like 10 to 9. On the last level
it's at the edge of what sharp eyes can see: OKLab ends at 1, half of the 2 at which most people stop seeing a
difference. RGB and HSB end where their typical grid looks about as hard: RGB at 9, since one RGB step is only about
0.1 in OKLab, and HSB at 2.5, since a hue or saturation change looks less than half as big as a brightness change of
the same number. With the defaults, a typical grid gets too close for most people to see at about level 25 of 30, in
all three; the levels after it are for sharp eyes on a good screen.

With the defaults (OKLab, 30 levels):

`30 · 27 · 24 · 21 · 19 · 17 · 15 · 13 · 12 · 10 · 9.3 · 8.3 · 7.3 · 6.5 · 5.8 · 5.2 · 4.6 · 4.1 · 3.6 · 3.2 · 2.9 · 2.6 · 2.3 · 2 · 1.8 · 1.6 · 1.4 · 1.3 · 1.1 · 1`

With RGB, 120 and 30 levels (in whole steps, and holding up a little longer at first, since 120 is only about 13 in
OKLab):

`120 · 118 · 115 · 110 · 105 · 100 · 94 · 88 · 82 · 77 · 71 · 66 · 60 · 55 · 50 · 46 · 42 · 38 · 34 · 30 · 27 · 24 · 22 · 19 · 17 · 15 · 13 · 12 · 10 · 9`

With HSB, 60 and 30 levels:

`60 · 54 · 48 · 43 · 39 · 35 · 31 · 28 · 25 · 22 · 20 · 18 · 16 · 14 · 13 · 12 · 10 · 9.3 · 8.3 · 7.5 · 6.7 · 6 · 5.4 · 4.8 · 4.3 · 3.9 · 3.5 · 3.1 · 2.8 · 2.5`

What the number means depends on the colors setting:

- **RGB**: the red, green and blue values (0–255) of the odd cell are each a little higher or lower than the others';
  the difference is the sum of the three changes, spread as evenly as it goes. 120 is about 40 per channel, and 9, on
  the last level, is 3 per channel. Each channel goes up or down at random, so the odd cell may be lighter, darker, or
  a slightly different hue. The same number looks bigger on some colors than on others, so grids that would look much
  easier or harder than usual for their number are skipped: the grids of a level stay about as hard.
- **HSB** (hue, saturation, brightness; a close cousin of HSV, HSL and HSI): the odd cell differs in one of the three,
  picked at random for every grid: its hue by that many degrees, or its saturation or brightness by that many percent.
  It's the least predictable of the three: the same number looks about twice as big as a brightness change as it does
  as a hue or saturation change, and bigger on some colors than on others.
- **OKLab**: a color space made so that the distance between two colors matches how different they look (Björn
  Ottosson, 2020). The odd color lies a set distance away from the others, in a random direction, so every grid of a
  level is about as hard as the others, whatever its colors. The difference is that distance times 100; most people
  stop seeing a difference at about 2, and the last level is 1.

The colors of every grid are random, but they get harder over the game. The first levels get comfortable colors,
neither dark nor pale, neither gray nor vivid. Level by level, darker, paler, grayer and more vivid colors join in,
but never very dark ones: dark colors hide differences on most screens.

How small a difference you can see depends a lot on your screen: for the best chance, turn off night light and other
blue-light filters, and turn the brightness up.

## Download

Ready-to-play builds for Windows, macOS (Apple Silicon) and Linux are on the
[Releases](https://github.com/numankaraaslan/ColorDetectorFX/releases) page. Java is bundled, so there is nothing to
install.

- **Windows:** unzip `ColorDetectorFX-<version>-windows-x64.zip` and run `ColorDetectorFX\ColorDetectorFX.exe`.
  SmartScreen may warn that the app is unrecognized because it isn't signed: click *More info*, then *Run anyway*.
- **macOS:** unzip `ColorDetectorFX-<version>-macos-arm64.zip` and open `ColorDetectorFX.app`. The app isn't signed,
  so the first time, right-click it and choose *Open*, or run `xattr -cr ColorDetectorFX.app` in a terminal. Intel
  Macs can run the game from source.
- **Linux:** run `tar -xzf ColorDetectorFX-<version>-linux-x64.tar.gz`, then `./ColorDetectorFX/bin/ColorDetectorFX`.
  It needs a desktop with GTK 3.

## Requirements

To build and run from source:

- JDK 25
- Maven 3.9+

## Run

```bash
mvn javafx:run
```

Or build a single runnable jar:

```bash
mvn -DskipTests package
java -jar target/ColorDetectorFX.jar
```

## Technical overview

- Java 25 and JavaFX 27, built with Maven. No other libraries.
- `com.numankaraaslan.colordetector.game` holds the rules and the state of a game, with no JavaFX in it: the settings,
  the difficulty curve, the color models and their math (HSB, OKLab), the colors of a grid, the levels and the lives.
- `com.numankaraaslan.colordetector.ui` is the JavaFX side: one screen (`GameScreen`) with the grid and the cards, and
  the overlays (menu, how to play). It is laid out on a fixed 1920×1080 canvas that `FitPane` scales to the window.
- The cells are plain JavaFX rectangles filled with the colors of the grid, with nothing on top of them that could
  change how they look. All other looks are in the CSS files under
  `src/main/resources/com/numankaraaslan/colordetector/css/`. The light and dark themes are two sets of colors in
  `app.css`.
- `Main` is a plain class that launches `ColorDetectorApp`: a jar whose main class is a JavaFX `Application` doesn't
  start with `java -jar` ("JavaFX runtime components are missing").

## Releasing

The downloads are built by GitHub Actions ([release.yml](.github/workflows/release.yml)). To publish a version, push a
tag that starts with `v`:

```bash
git tag v1.0.0
git push origin v1.0.0
```

This builds the game on Windows, macOS and Linux with `jpackage` and attaches the three archives to a new GitHub
Release, with notes generated from the commits.

- The version in the file names comes from the tag. A tag with a suffix, such as `v1.2.0-beta1`, is marked as a
  pre-release. Use version 1.0.0 or higher, because macOS packaging rejects a major version of 0.
- Keep the version in `pom.xml` and `ColorDetectorApp.VERSION` (shown in the menu) equal to the tag.
- Only the newest version is kept: publishing a release deletes all older releases and their downloads (their tags
  stay). Publishing a pre-release deletes nothing.
- Running the workflow by hand from the Actions tab builds the same archives and keeps them as workflow artifacts,
  without publishing a release.
- The app icon is `colordetectorfx-icon.png` in `src/main/resources/com/numankaraaslan/colordetector/images/` (also
  the window icon) and `packaging/colordetectorfx-icon.ico` (Windows: the icon of `ColorDetectorFX.exe`, with 16
  to 256 px sizes inside). Without them, the window and the apps would get the default Java icon.

## License

The source code is released under the [MIT License](LICENSE).
