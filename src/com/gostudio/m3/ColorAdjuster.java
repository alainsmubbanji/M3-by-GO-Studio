package com.gostudio.m3;

import android.graphics.Color;

/**
 * Ajustement intelligent des couleurs
 * M3 by GO Studio LLC - V3
 *
 * PaletteGenerator n'utilise que la teinte et la chroma du seed
 * (les tonalités sont fixées par M3). Éclaircir ou assombrir le seed
 * ne sert donc plus à rien et ne ferait que le délaver.
 */
public final class ColorAdjuster {

    /** Seed utilisé quand la couleur reçue est grise (teinte sans sens). */
    public static final int FALLBACK_SEED = 0xFF6750A4;

    private static final float GRAY_CHROMA = 5f;

    private ColorAdjuster() {
        // Empêche l'instanciation
    }

    /**
     * Prépare un seed : opaque, et remplacé par FALLBACK_SEED
     * s'il est (presque) gris. Sinon la couleur est conservée telle quelle.
     */
    public static int adjust(int color) {

        color = 0xFF000000 | color;

        if (GoTonal.fromColor(color)[1] < GRAY_CHROMA) {
            return FALLBACK_SEED;
        }

        return color;
    }

    /**
     * Corrige une couleur d'accent : même teinte et même chroma,
     * tonalité ramenée entre 35 et 80 pour rester lisible.
     */
    public static int adjustAccent(int color) {

        color = 0xFF000000 | color;

        float[] lch = GoTonal.fromColor(color);

        if (lch[1] < GRAY_CHROMA) {
            return color;
        }

        float tone = Math.max(35f, Math.min(80f, lch[2]));

        if (tone == lch[2]) {
            return color;
        }

        return GoTonal.color(lch[0], lch[1], tone);
    }

    /** Éclaircit une couleur vers le blanc (conservé pour compatibilité). */
    public static int lighten(int color, float amount) {

        amount = clamp01(amount);

        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);

        r += (int) ((255 - r) * amount);
        g += (int) ((255 - g) * amount);
        b += (int) ((255 - b) * amount);

        return Color.argb(Color.alpha(color), r, g, b);
    }

    /** Assombrit une couleur vers le noir (conservé pour compatibilité). */
    public static int darken(int color, float amount) {

        amount = clamp01(amount);

        int r = (int) (Color.red(color) * (1f - amount));
        int g = (int) (Color.green(color) * (1f - amount));
        int b = (int) (Color.blue(color) * (1f - amount));

        return Color.argb(Color.alpha(color), r, g, b);
    }

    /** Applique l'alpha de 'original' à la couleur 'adjusted'. */
    public static int preserveAlpha(int original, int adjusted) {

        return Color.argb(
                Color.alpha(original),
                Color.red(adjusted),
                Color.green(adjusted),
                Color.blue(adjusted)
        );
    }

    private static float clamp01(float v) {
        if (v < 0f) return 0f;
        if (v > 1f) return 1f;
        return v;
    }
}
