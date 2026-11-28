package com.gostudio.m3;

import android.graphics.Color;

/**
 * Analyse simple et légère d'une couleur
 * M3 by GO Studio LLC - V3
 *
 * Cette classe analyse une couleur sans la modifier.
 * La luminosité est maintenant la clarté perceptuelle L* (0 à 1),
 * la même échelle que les tonalités de Material 3.
 */
public final class ColorAnalyzer {

    private ColorAnalyzer() {
        // Empêche l'instanciation
    }

    /** Chroma minimale pour qu'une couleur ne soit pas "grise". */
    private static final float GRAY_CHROMA = 8f;

    /** Vérifie si la couleur est sombre (même règle que ColorUtils.isDark). */
    public static boolean isDark(int color) {
        return getLuminance(color) < 0.5f;
    }

    /** Vérifie si la couleur est claire. */
    public static boolean isLight(int color) {
        return !isDark(color);
    }

    /**
     * Clarté perceptuelle L*, entre 0 et 1
     * (0 = noir, 0.5 = gris moyen, 1 = blanc).
     */
    public static float getLuminance(int color) {
        return GoTonal.fromColor(color)[2] / 100f;
    }

    /** Chroma (intensité de la couleur) : 0 = gris, ~50+ = très vive. */
    public static float getChroma(int color) {
        return GoTonal.fromColor(color)[1];
    }

    /** Vérifie si la couleur est très sombre. */
    public static boolean isVeryDark(int color) {
        return getLuminance(color) < 0.20f;
    }

    /** Vérifie si la couleur est très claire. */
    public static boolean isVeryLight(int color) {
        return getLuminance(color) > 0.90f;
    }

    /** Saturation HSV approximative, entre 0 et 1. */
    public static float getSaturation(int color) {

        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;

        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));

        if (max == 0f) {
            return 0f;
        }

        return (max - min) / max;
    }

    /** Vérifie si la couleur est très saturée. */
    public static boolean isHighlySaturated(int color) {
        return getSaturation(color) >= 0.70f;
    }

    /** Vérifie si la couleur est peu saturée. */
    public static boolean isLowSaturation(int color) {
        return getSaturation(color) <= 0.15f;
    }

    /** Vérifie si la couleur est proche du gris. */
    public static boolean isNearGray(int color) {
        return getChroma(color) < GRAY_CHROMA;
    }

    /** Couleur intéressante pour servir d'accent. */
    public static boolean isGoodAccent(int color) {

        float[] lch = GoTonal.fromColor(color);
        float tone = lch[2] / 100f;

        return tone >= 0.20f
                && tone <= 0.90f
                && lch[1] >= GRAY_CHROMA;
    }

    /**
     * 0 = très sombre, 1 = sombre, 2 = équilibrée,
     * 3 = claire, 4 = très claire
     */
    public static int getBrightnessLevel(int color) {

        float l = getLuminance(color);

        if (l < 0.20f) return 0;
        if (l < 0.50f) return 1;
        if (l < 0.70f) return 2;
        if (l < 0.90f) return 3;

        return 4;
    }
}
