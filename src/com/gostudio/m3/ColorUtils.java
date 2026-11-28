package com.gostudio.m3;

import android.graphics.Color;

/**
 * M3 by GO Studio LLC - ColorUtils V2
 */
public final class ColorUtils {

    private ColorUtils() {
        // Empêche l'instanciation
    }

    /** Éclaircit une couleur (0.0f à 1.0f). */
    public static int lighten(int color, float amount) {
        amount = clamp(amount);
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        r += (int) ((255 - r) * amount);
        g += (int) ((255 - g) * amount);
        b += (int) ((255 - b) * amount);
        return Color.argb(Color.alpha(color), clamp(r), clamp(g), clamp(b));
    }

    /** Assombrit une couleur (0.0f à 1.0f). */
    public static int darken(int color, float amount) {
        amount = clamp(amount);
        int r = (int) (Color.red(color) * (1 - amount));
        int g = (int) (Color.green(color) * (1 - amount));
        int b = (int) (Color.blue(color) * (1 - amount));
        return Color.argb(Color.alpha(color), clamp(r), clamp(g), clamp(b));
    }

    /** Mélange deux couleurs (0 = color1, 1 = color2). */
    public static int blend(int color1, int color2, float ratio) {
        ratio = clamp(ratio);
        float inverse = 1f - ratio;
        int a = (int) (Color.alpha(color1) * inverse + Color.alpha(color2) * ratio);
        int r = (int) (Color.red(color1) * inverse + Color.red(color2) * ratio);
        int g = (int) (Color.green(color1) * inverse + Color.green(color2) * ratio);
        int b = (int) (Color.blue(color1) * inverse + Color.blue(color2) * ratio);
        return Color.argb(a, r, g, b);
    }

    /** Change l'alpha (0 à 255). */
    public static int withAlpha(int color, int alpha) {
        return Color.argb(clamp(alpha), Color.red(color),
                Color.green(color), Color.blue(color));
    }

    /** Luminance relative WCAG (0.0 à 1.0). */
    public static double relativeLuminance(int color) {
        double r = linear(Color.red(color) / 255.0);
        double g = linear(Color.green(color) / 255.0);
        double b = linear(Color.blue(color) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    /** Ratio de contraste WCAG entre deux couleurs (1 à 21). */
    public static double contrastRatio(int c1, int c2) {
        double l1 = relativeLuminance(c1);
        double l2 = relativeLuminance(c2);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    /** true si la couleur est sombre (le blanc contraste mieux que le noir). */
    public static boolean isDark(int color) {
        return relativeLuminance(color) < 0.179;
    }

    /** Noir ou blanc, selon le meilleur contraste. */
    public static int getContrastColor(int color) {
        return isDark(color) ? Color.WHITE : Color.BLACK;
    }

    /** Ajuste 'fg' jusqu'à atteindre le ratio de contraste voulu sur 'bg'. */
    public static int ensureContrast(int fg, int bg, double minRatio) {
        if (contrastRatio(fg, bg) >= minRatio) {
            return fg;
        }
        boolean darkBg = isDark(bg);
        int c = fg;
        for (int i = 0; i < 20; i++) {
            c = darkBg ? lighten(c, 0.1f) : darken(c, 0.1f);
            if (contrastRatio(c, bg) >= minRatio) {
                return c;
            }
        }
        return darkBg ? Color.WHITE : Color.BLACK;
    }

    /** Convertit une couleur en #RRGGBB. */
    public static String toHex(int color) {
        return String.format("#%02X%02X%02X",
                Color.red(color), Color.green(color), Color.blue(color));
    }

    /** Convertit #RRGGBB en couleur. */
    public static int fromHex(String hex) {
        return Color.parseColor(hex);
    }

    /** Ancienne luminance pondérée (0 à 255), conservée pour compatibilité. */
    public static double luminance(int color) {
        return (0.299 * Color.red(color))
                + (0.587 * Color.green(color))
                + (0.114 * Color.blue(color));
    }

    /** Fait pivoter la teinte (en degrés). */
    public static int rotateHue(int color, int degrees) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[0] = (hsv[0] + degrees) % 360f;
        if (hsv[0] < 0) {
            hsv[0] += 360f;
        }
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    private static double linear(double v) {
        return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    private static float clamp(float value) {
        if (value < 0f) return 0f;
        if (value > 1f) return 1f;
        return value;
    }

    private static int clamp(int value) {
        if (value < 0) return 0;
        if (value > 255) return 255;
        return value;
    }
}
