package com.gostudio.m3;

/**
 * Palette extraite d'un fond d'écran ou d'une image.
 *
 * M3 by GO Studio LLC - V3
 */
public class WallpaperPalette {

    public int dominantColor;
    public int vibrantColor;
    public int darkVibrantColor;
    public int lightVibrantColor;
    public int mutedColor;
    public int accentColor;

    /** Couleur de départ choisie pour la palette M3 (0 = non définie). */
    public int seedColor;

    /** Constructeur avec valeurs par défaut. */
    public WallpaperPalette() {

        dominantColor = 0xFF6750A4;
        vibrantColor = 0xFF6750A4;
        darkVibrantColor = 0xFF000000;
        lightVibrantColor = 0xFFFFFFFF;
        mutedColor = 0xFF808080;
        accentColor = 0xFF6750A4;
        seedColor = 0;
    }

    /** Constructeur complet (compatible V2, sans seed). */
    public WallpaperPalette(
            int dominantColor,
            int vibrantColor,
            int darkVibrantColor,
            int lightVibrantColor,
            int mutedColor,
            int accentColor) {

        this(dominantColor, vibrantColor, darkVibrantColor,
                lightVibrantColor, mutedColor, accentColor, 0);
    }

    /** Constructeur complet avec seed. */
    public WallpaperPalette(
            int dominantColor,
            int vibrantColor,
            int darkVibrantColor,
            int lightVibrantColor,
            int mutedColor,
            int accentColor,
            int seedColor) {

        this.dominantColor = dominantColor;
        this.vibrantColor = vibrantColor;
        this.darkVibrantColor = darkVibrantColor;
        this.lightVibrantColor = lightVibrantColor;
        this.mutedColor = mutedColor;
        this.accentColor = accentColor;
        this.seedColor = seedColor;
    }

    /** Couleur principale : le seed choisi, sinon vibrant, sinon dominant. */
    public int getPrimaryColor() {

        if (seedColor != 0) {
            return seedColor;
        }

        if (vibrantColor != 0) {
            return vibrantColor;
        }

        return dominantColor;
    }

    /** Meilleure couleur d'accent. */
    public int getAccentColor() {

        if (accentColor != 0) {
            return accentColor;
        }

        return getPrimaryColor();
    }

    /** Au moins une couleur exploitable. */
    public boolean isValid() {

        return seedColor != 0
                || dominantColor != 0
                || vibrantColor != 0
                || accentColor != 0;
    }
}
