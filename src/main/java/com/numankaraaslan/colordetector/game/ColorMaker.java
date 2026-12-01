package com.numankaraaslan.colordetector.game;

import java.util.Random;

/**
 * Makes the two colors of a grid: a random base color, and the odd color, the difference of the level away from it in
 * the way of the color model.
 *
 * <p>The base colors have any hue, but the colors get harder over the game: they come from a range of how light and how
 * colorful they look (OKLab lightness and chroma) that starts in a comfortable middle on level 1 and widens level by
 * level. After rounding to whole RGB values the two colors always differ.</p>
 */
public final class ColorMaker
{
    /*
     * The range of the base colors, by OKLab lightness (0 is black, 1 white) and chroma (0 is gray). On level 1 it is a
     * comfortable middle, neither dark nor pale, neither gray nor vivid: there differences are easiest to see. On the last
     * level it is wider: darker, paler, grayer and more vivid colors come in. The levels between get a range between the
     * two. It never gets very dark: the bright board around the grid and the light of the room wash out differences in
     * dark colors, far more than OKLab's math knows.
     */
    private static final double FIRST_MIN_LIGHTNESS = 0.6;
    private static final double FIRST_MAX_LIGHTNESS = 0.85;
    private static final double LAST_MIN_LIGHTNESS = 0.45;
    private static final double LAST_MAX_LIGHTNESS = 0.92;
    private static final double FIRST_MIN_CHROMA = 0.04;
    private static final double FIRST_MAX_CHROMA = 0.16;
    private static final double LAST_MIN_CHROMA = 0;
    private static final double LAST_MAX_CHROMA = 0.4;
    /**
     * The candidates for base colors, in HSB: any hue, and a saturation and brightness within these. The range above
     * picks among them.
     */
    private static final double MIN_SATURATION = 0.1;
    private static final double MAX_SATURATION = 0.9;
    private static final double MIN_BRIGHTNESS = 0.35;
    private static final double MAX_BRIGHTNESS = 0.95;
    /** A hue or saturation change needs some color to show on: such base colors are at least this colorful and bright. */
    private static final double COLORFUL_SATURATION = 0.45;
    private static final double COLORFUL_BRIGHTNESS = 0.5;
    /** The odd color of an HSB brightness change stays at least this bright. */
    private static final double MIN_ODD_BRIGHTNESS = 0.05;
    /** The most one RGB channel can change: half its range, so that one way, up or down, always fits. */
    private static final int MAX_CHANNEL_STEP = 127;
    /**
     * How different a typical RGB grid looks per step of difference, as OKLab distance: 0.0011, the same from 9 steps to
     * 300 (120 steps look like 0.13, or 13 in the game's OKLab unit).
     */
    private static final double RGB_TYPICAL_LOOK = 0.0011;
    /**
     * How much easier or harder than typical an RGB grid may look: 15% either way. About 7 grids in 10 fit; the others,
     * like a vivid red made a little more vivid, are made again.
     */
    private static final double RGB_TOLERANCE = 0.15;
    private static final int TRIES = 100;
    private static final int OKLAB_DIRECTIONS = 60;

    /** What an HSB change changes. */
    private enum Part
    {
        HUE, SATURATION, BRIGHTNESS
    }

    private ColorMaker()
    {
    }

    /**
     * The colors of a grid.
     *
     * @param model      how the odd color differs
     * @param difference how much it differs, in the unit of the model (rounded to a whole number for RGB)
     * @param progress   how far into the game the level is, from 0 on level 1 to 1 on the last: it sets the range of the
     *                   base color
     * @param random     the source of the random choices
     */
    public static ColorPair make(ColorModel model, double difference, double progress, Random random)
    {
        if (model == ColorModel.RGB)
        {
            return rgb((int) Math.round(difference), progress, random);
        }
        if (model == ColorModel.HSB)
        {
            return hsb(difference, progress, random);
        }
        return oklab(difference / 100, progress, random);
    }

    /**
     * RGB: the difference is spread over red, green and blue as evenly as it goes (what's left over goes to random
     * channels), and each channel goes up or down at random, whichever way fits. A difference of 1 changes one channel by
     * one.
     *
     * <p>The same RGB difference looks bigger on some colors than on others. Grids that look much easier or harder than
     * typical for their difference are made again, so every grid of a level is about as hard; the difference stays the
     * true sum of the channel changes.</p>
     */
    static ColorPair rgb(int difference, double progress, Random random)
    {
        if (difference < 1 || difference > 3 * MAX_CHANNEL_STEP)
        {
            throw new IllegalArgumentException("An RGB difference must be between 1 and " + 3 * MAX_CHANNEL_STEP + ", not " + difference);
        }
        double typical = RGB_TYPICAL_LOOK * difference;
        ColorPair pair = rgbPair(difference, progress, random);
        for (int attempt = 1; attempt < TRIES && Math.abs(Oklab.distance(pair.base(), pair.odd()) - typical) > RGB_TOLERANCE * typical; attempt++)
        {
            pair = rgbPair(difference, progress, random);
        }
        // after that many tries without a typical grid (practically impossible), the last one will do
        return pair;
    }

    /** One try at RGB colors: a base color, and the difference spread over its channels. */
    private static ColorPair rgbPair(int difference, double progress, Random random)
    {
        int[] steps = split(difference, random);
        int[] base = baseColor(progress, random).channels();
        int[] odd = new int[3];
        for (int channel = 0; channel < 3; channel++)
        {
            boolean up = random.nextBoolean();
            if (base[channel] + steps[channel] > Rgb.MAX)
            {
                up = false;
            }
            else if (base[channel] - steps[channel] < 0)
            {
                up = true;
            }
            odd[channel] = up ? base[channel] + steps[channel] : base[channel] - steps[channel];
        }
        return new ColorPair(Rgb.of(base), Rgb.of(odd));
    }

    /** Spreads a difference over the three channels as evenly as it goes, in a random order: 7 gives 3, 2 and 2. */
    private static int[] split(int difference, Random random)
    {
        int[] steps = { difference / 3, difference / 3, difference / 3 };
        int first = random.nextInt(3);
        for (int extra = 0; extra < difference % 3; extra++)
        {
            steps[(first + extra) % 3]++;
        }
        return steps;
    }

    /**
     * HSB: one of hue, saturation and brightness, picked at random, is off by the difference: in degrees for the hue, in
     * percent for the others.
     */
    static ColorPair hsb(double difference, double progress, Random random)
    {
        Part part = Part.values()[random.nextInt(Part.values().length)];
        for (int attempt = 0; attempt < 2 * TRIES; attempt++)
        {
            ColorPair pair = hsbPair(part, difference, random);
            // the base color must be in the range of the level, but after many misses any will do: never fail
            if (pair != null && (attempt >= TRIES || suits(pair.base(), progress)))
            {
                return pair;
            }
        }
        // a change too small to survive rounding, every time: practically impossible, but never fail
        return rgb(1, progress, random);
    }

    /** One try at HSB colors; null when rounding made the two colors alike. */
    private static ColorPair hsbPair(Part part, double difference, Random random)
    {
        double hue = random.nextDouble() * 360;
        double oddHue = hue;
        double saturation;
        double oddSaturation;
        double brightness;
        double oddBrightness;
        if (part == Part.HUE)
        {
            saturation = between(random, COLORFUL_SATURATION, MAX_SATURATION);
            oddSaturation = saturation;
            brightness = between(random, COLORFUL_BRIGHTNESS, MAX_BRIGHTNESS);
            oddBrightness = brightness;
            oddHue = random.nextBoolean() ? hue + difference : hue - difference;
        }
        else if (part == Part.SATURATION)
        {
            double[] values = shifted(random, MIN_SATURATION, MAX_SATURATION, 0, 1, difference / 100);
            saturation = values[0];
            oddSaturation = values[1];
            brightness = between(random, COLORFUL_BRIGHTNESS, MAX_BRIGHTNESS);
            oddBrightness = brightness;
        }
        else
        {
            saturation = between(random, MIN_SATURATION, MAX_SATURATION);
            oddSaturation = saturation;
            double[] values = shifted(random, MIN_BRIGHTNESS, MAX_BRIGHTNESS, MIN_ODD_BRIGHTNESS, 1, difference / 100);
            brightness = values[0];
            oddBrightness = values[1];
        }
        Rgb base = Rgb.fromHsb(hue, saturation, brightness);
        Rgb odd = Rgb.fromHsb(oddHue, oddSaturation, oddBrightness);
        if (base.equals(odd))
        {
            return null;
        }
        return new ColorPair(base, odd);
    }

    /**
     * A value from {@code low} to {@code high}, and the same value moved up or down by {@code step} without leaving
     * {@code min} to {@code max}: {value, moved}. The way is random where both fit. When no value from low to high can
     * move that far, the value comes from min to max instead.
     */
    private static double[] shifted(Random random, double low, double high, double min, double max, double step)
    {
        boolean up = random.nextBoolean();
        for (int turn = 0; turn < 2; turn++)
        {
            double from = up ? low : Math.max(low, min + step);
            double to = up ? Math.min(high, max - step) : high;
            if (from <= to)
            {
                double value = between(random, from, to);
                return new double[] { value, up ? value + step : value - step };
            }
            up = !up;
        }
        double value = between(random, min, Math.max(min, max - step));
        return new double[] { value, Math.min(max, value + step) };
    }

    /**
     * OKLab: the odd color lies the distance away from the base color, in a random direction, as close to that distance as
     * whole RGB values allow.
     */
    static ColorPair oklab(double distance, double progress, Random random)
    {
        for (int attempt = 0; attempt < TRIES; attempt++)
        {
            Rgb base = baseColor(progress, random);
            double[] lab = Oklab.fromRgb(base);
            for (int turn = 0; turn < OKLAB_DIRECTIONS; turn++)
            {
                double[] direction = direction(random);
                double[] point = { lab[0] + distance * direction[0], lab[1] + distance * direction[1], lab[2] + distance * direction[2] };
                Rgb odd = Oklab.toRgb(point);
                if (odd != null)
                {
                    odd = nearest(base, odd, distance);
                    if (!odd.equals(base))
                    {
                        return new ColorPair(base, odd);
                    }
                }
            }
        }
        return grays(distance, random);
    }

    /** A random direction in OKLab, all directions alike: a vector of length 1. */
    private static double[] direction(Random random)
    {
        double lightness = random.nextGaussian();
        double greenRed = random.nextGaussian();
        double blueYellow = random.nextGaussian();
        double length = Math.sqrt(lightness * lightness + greenRed * greenRed + blueYellow * blueYellow);
        if (length < 1e-9)
        {
            return new double[] { 1, 0, 0 };
        }
        return new double[] { lightness / length, greenRed / length, blueYellow / length };
    }

    /**
     * Of {@code odd} and the colors one step around it in each channel, the one whose distance from {@code base} comes
     * closest to {@code distance}. Never base itself, unless odd is base and has no other neighbor (it always has).
     */
    private static Rgb nearest(Rgb base, Rgb odd, double distance)
    {
        Rgb best = odd;
        double bestError = odd.equals(base) ? Double.MAX_VALUE : Math.abs(Oklab.distance(base, odd) - distance);
        for (int red = odd.red() - 1; red <= odd.red() + 1; red++)
        {
            for (int green = odd.green() - 1; green <= odd.green() + 1; green++)
            {
                for (int blue = odd.blue() - 1; blue <= odd.blue() + 1; blue++)
                {
                    if (!fits(red) || !fits(green) || !fits(blue))
                    {
                        continue;
                    }
                    Rgb candidate = new Rgb(red, green, blue);
                    if (candidate.equals(base))
                    {
                        continue;
                    }
                    double error = Math.abs(Oklab.distance(base, candidate) - distance);
                    if (error < bestError)
                    {
                        best = candidate;
                        bestError = error;
                    }
                }
            }
        }
        return best;
    }

    /** The way out when no colorful pair fits: two grays the distance apart in lightness, which always fit on screen. */
    private static ColorPair grays(double distance, Random random)
    {
        Rgb dark = Oklab.toRgb(new double[] { 0.5 - distance / 2, 0, 0 });
        Rgb light = Oklab.toRgb(new double[] { 0.5 + distance / 2, 0, 0 });
        if (random.nextBoolean())
        {
            return new ColorPair(dark, light);
        }
        return new ColorPair(light, dark);
    }

    /**
     * A random base color in the range of the level, of any hue. About a third of the candidates fit on level 1, more
     * later, so the tries never run out in practice; if they do, the last candidate will do.
     */
    private static Rgb baseColor(double progress, Random random)
    {
        Rgb color = candidate(random);
        for (int attempt = 1; attempt < TRIES && !suits(color, progress); attempt++)
        {
            color = candidate(random);
        }
        return color;
    }

    /** A candidate for a base color: any hue, neither too pale nor too dark in HSB. */
    private static Rgb candidate(Random random)
    {
        return Rgb.fromHsb(random.nextDouble() * 360, between(random, MIN_SATURATION, MAX_SATURATION), between(random, MIN_BRIGHTNESS, MAX_BRIGHTNESS));
    }

    /** Whether a base color is in the range of the level: as light and as colorful as that range allows. */
    private static boolean suits(Rgb color, double progress)
    {
        double[] lab = Oklab.fromRgb(color);
        double chroma = Math.hypot(lab[1], lab[2]);
        boolean light = lab[0] >= mix(FIRST_MIN_LIGHTNESS, LAST_MIN_LIGHTNESS, progress) && lab[0] <= mix(FIRST_MAX_LIGHTNESS, LAST_MAX_LIGHTNESS, progress);
        boolean colorful = chroma >= mix(FIRST_MIN_CHROMA, LAST_MIN_CHROMA, progress) && chroma <= mix(FIRST_MAX_CHROMA, LAST_MAX_CHROMA, progress);
        return light && colorful;
    }

    /** A value of the range for this progress: the one of level 1, the one of the last level, or one between them. */
    private static double mix(double first, double last, double progress)
    {
        return first + (last - first) * progress;
    }

    private static boolean fits(int channel)
    {
        return channel >= 0 && channel <= Rgb.MAX;
    }

    private static double between(Random random, double from, double to)
    {
        return from + random.nextDouble() * (to - from);
    }
}
