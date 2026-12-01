package com.numankaraaslan.colordetector.game;

import java.util.Locale;

/**
 * A color as the screen shows it: red, green and blue, each a whole number from 0 to 255 (sRGB).
 *
 * @param red   0 to 255
 * @param green 0 to 255
 * @param blue  0 to 255
 */
public record Rgb(int red, int green, int blue)
{
    /** The largest value of a channel. */
    public static final int MAX = 255;

    public Rgb
    {
        checkChannel("red", red);
        checkChannel("green", green);
        checkChannel("blue", blue);
    }

    /** A color from its three values in the order red, green, blue. */
    public static Rgb of(int[] channels)
    {
        return new Rgb(channels[0], channels[1], channels[2]);
    }

    /**
     * A color from hue, saturation and brightness (the HSB model, also called HSV), rounded to whole values.
     *
     * @param hue        in degrees; any value, it wraps around (360 is 0 again)
     * @param saturation 0 (gray) to 1 (full color)
     * @param brightness 0 (black) to 1 (full brightness)
     */
    public static Rgb fromHsb(double hue, double saturation, double brightness)
    {
        double angle = ((hue % 360) + 360) % 360;
        double value = clamp(brightness);
        double chroma = value * clamp(saturation);
        double sector = angle / 60;
        double second = chroma * (1 - Math.abs(sector % 2 - 1));
        double[] rgb;
        if (sector < 1)
        {
            rgb = new double[] { chroma, second, 0 };
        }
        else if (sector < 2)
        {
            rgb = new double[] { second, chroma, 0 };
        }
        else if (sector < 3)
        {
            rgb = new double[] { 0, chroma, second };
        }
        else if (sector < 4)
        {
            rgb = new double[] { 0, second, chroma };
        }
        else if (sector < 5)
        {
            rgb = new double[] { second, 0, chroma };
        }
        else
        {
            rgb = new double[] { chroma, 0, second };
        }
        double lift = value - chroma;
        return new Rgb(channel(rgb[0] + lift), channel(rgb[1] + lift), channel(rgb[2] + lift));
    }

    /** A share from 0 to 1 as a whole channel value from 0 to 255. */
    static int channel(double share)
    {
        return (int) Math.round(clamp(share) * MAX);
    }

    /** The three values in the order red, green, blue. */
    public int[] channels()
    {
        return new int[] { red, green, blue };
    }

    /** The color as a hex code, like {@code #6A8FD2}. */
    public String hex()
    {
        return String.format(Locale.ROOT, "#%02X%02X%02X", red, green, blue);
    }

    private static double clamp(double share)
    {
        return Math.max(0, Math.min(1, share));
    }

    private static void checkChannel(String name, int value)
    {
        if (value < 0 || value > MAX)
        {
            throw new IllegalArgumentException(name + " must be between 0 and " + MAX + ", not " + value);
        }
    }
}
