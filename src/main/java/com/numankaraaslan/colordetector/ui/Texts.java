package com.numankaraaslan.colordetector.ui;

import com.numankaraaslan.colordetector.game.ColorModel;
import com.numankaraaslan.colordetector.game.GameSettings;
import java.util.Locale;

/** Texts built from numbers and settings, shared by the views. */
final class Texts
{
    private Texts()
    {
    }

    /** "1 life", "3 lives". */
    static String count(int count, String one, String many)
    {
        return count + " " + (count == 1 ? one : many);
    }

    /** The name of a color model, as the menu shows it. */
    static String modelName(ColorModel model)
    {
        if (model == ColorModel.HSB)
        {
            return "HSB";
        }
        if (model == ColorModel.OKLAB)
        {
            return "OKLab";
        }
        return "RGB";
    }

    /** The unit of the difference of a color model, shown under the difference. */
    static String unit(ColorModel model)
    {
        if (model == ColorModel.HSB)
        {
            return "HSB degrees or percent";
        }
        if (model == ColorModel.OKLAB)
        {
            return "OKLab distance × 100";
        }
        return "RGB steps";
    }

    /** A difference: whole from 10 up (and when it's about whole), with one decimal below: "120", "9.6", "1". */
    static String difference(double value)
    {
        double whole = Math.round(value);
        if (value >= 10 || Math.abs(value - whole) < 0.05)
        {
            return String.valueOf((long) whole);
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }

    /** "7 × 7". */
    static String grid(int size)
    {
        return size + " × " + size;
    }

    /** The settings in five lines, for the This game card. */
    static String summary(GameSettings settings)
    {
        String colors = modelName(settings.model()) + " · " + count(settings.levels(), "level", "levels");
        String difference = "Difference " + settings.firstDifference() + " down to " + difference(settings.model().last());
        String grid = "Grid " + grid(settings.gridSize());
        if (settings.growing() && settings.gridSize(settings.levels()) > settings.gridSize())
        {
            grid = grid + ", growing to " + grid(settings.gridSize(settings.levels()));
        }
        String hints = settings.hints() > 0 ? count(settings.hints(), "hint", "hints") : "no hints";
        String help = count(settings.lives(), "life", "lives") + " · " + hints;
        String time = settings.timed() ? count(settings.seconds(), "second", "seconds") + " per grid" : "No timer";
        return colors + "\n" + difference + "\n" + grid + "\n" + help + "\n" + time;
    }

    /** ", with 2 hints" to add to a result, or nothing when no hint was used. */
    static String withHints(int used)
    {
        return used > 0 ? ", with " + count(used, "hint", "hints") : "";
    }
}
