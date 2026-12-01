package com.numankaraaslan.colordetector.game;

/**
 * OKLab, a color space by Björn Ottosson (2020), made so that the distance between two colors matches how different they
 * look, whatever the colors. A point is {L, a, b}: L is the lightness from 0 (black) to 1 (white), a runs from green to
 * red, and b from blue to yellow. Most people stop seeing a difference below a distance of about 0.02.
 */
public final class Oklab
{
    /** How far outside 0 to 1 a linear channel may fall and still count as on screen: rounding errors. */
    private static final double TOLERANCE = 1e-4;

    private Oklab()
    {
    }

    /** The OKLab point {L, a, b} of a color. */
    public static double[] fromRgb(Rgb color)
    {
        double red = toLinear(color.red());
        double green = toLinear(color.green());
        double blue = toLinear(color.blue());
        double longCone = Math.cbrt(0.4122214708 * red + 0.5363325363 * green + 0.0514459929 * blue);
        double mediumCone = Math.cbrt(0.2119034982 * red + 0.6806995451 * green + 0.1073969566 * blue);
        double shortCone = Math.cbrt(0.0883024619 * red + 0.2817188376 * green + 0.6299787005 * blue);
        double lightness = 0.2104542553 * longCone + 0.7936177850 * mediumCone - 0.0040720468 * shortCone;
        double greenRed = 1.9779984951 * longCone - 2.4285922050 * mediumCone + 0.4505937099 * shortCone;
        double blueYellow = 0.0259040371 * longCone + 0.7827717662 * mediumCone - 0.8086757660 * shortCone;
        return new double[] { lightness, greenRed, blueYellow };
    }

    /** The color of an OKLab point, rounded to whole values, or null when no screen can show it. */
    public static Rgb toRgb(double[] lab)
    {
        double longCone = cube(lab[0] + 0.3963377774 * lab[1] + 0.2158037573 * lab[2]);
        double mediumCone = cube(lab[0] - 0.1055613458 * lab[1] - 0.0638541728 * lab[2]);
        double shortCone = cube(lab[0] - 0.0894841775 * lab[1] - 1.2914855480 * lab[2]);
        double red = 4.0767416621 * longCone - 3.3077115913 * mediumCone + 0.2309699292 * shortCone;
        double green = -1.2684380046 * longCone + 2.6097574011 * mediumCone - 0.3413193965 * shortCone;
        double blue = -0.0041960863 * longCone - 0.7034186147 * mediumCone + 1.7076147010 * shortCone;
        if (!onScreen(red) || !onScreen(green) || !onScreen(blue))
        {
            return null;
        }
        return new Rgb(Rgb.channel(toGamma(red)), Rgb.channel(toGamma(green)), Rgb.channel(toGamma(blue)));
    }

    /** The distance between two colors in OKLab: how different they look. */
    public static double distance(Rgb first, Rgb second)
    {
        double[] one = fromRgb(first);
        double[] two = fromRgb(second);
        double lightness = one[0] - two[0];
        double greenRed = one[1] - two[1];
        double blueYellow = one[2] - two[2];
        return Math.sqrt(lightness * lightness + greenRed * greenRed + blueYellow * blueYellow);
    }

    private static double cube(double value)
    {
        return value * value * value;
    }

    private static boolean onScreen(double linear)
    {
        return linear >= -TOLERANCE && linear <= 1 + TOLERANCE;
    }

    /** An sRGB channel value as linear light, 0 to 1. */
    private static double toLinear(int channel)
    {
        double share = channel / (double) Rgb.MAX;
        if (share <= 0.04045)
        {
            return share / 12.92;
        }
        return Math.pow((share + 0.055) / 1.055, 2.4);
    }

    /** Linear light as an sRGB share, 0 to 1. */
    private static double toGamma(double linear)
    {
        double light = Math.max(0, Math.min(1, linear));
        if (light <= 0.0031308)
        {
            return 12.92 * light;
        }
        return 1.055 * Math.pow(light, 1 / 2.4) - 0.055;
    }
}
