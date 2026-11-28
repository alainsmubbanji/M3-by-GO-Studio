package com.gostudio.m3;

/**
 * M3 by GO Studio LLC
 * GoTonal : conversion couleur <-> (teinte, chroma, tonalité) en LCh.
 * Aucune dépendance à Material Components.
 */
public final class GoTonal {

    private GoTonal() {}

    /** ARGB -> {teinte 0-360, chroma, tonalité 0-100} */
    public static float[] fromColor(int argb) {
        double r = lin(((argb >> 16) & 255) / 255.0);
        double g = lin(((argb >> 8) & 255) / 255.0);
        double b = lin((argb & 255) / 255.0);
        double x = 0.4124 * r + 0.3576 * g + 0.1805 * b;
        double y = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        double z = 0.0193 * r + 0.1192 * g + 0.9505 * b;
        double fx = f(x / 0.95047), fy = f(y), fz = f(z / 1.08883);
        double L = 116 * fy - 16;
        double A = 500 * (fx - fy);
        double B = 200 * (fy - fz);
        float h = (float) Math.toDegrees(Math.atan2(B, A));
        if (h < 0) h += 360f;
        return new float[]{h, (float) Math.hypot(A, B), (float) L};
    }

    /** Teinte + chroma + tonalité -> ARGB (chroma réduite si hors gamme). */
    public static int color(float hue, float chroma, float tone) {
        if (tone <= 0) return 0xFF000000;
        if (tone >= 100) return 0xFFFFFFFF;
        float lo = 0, hi = chroma;
        int best = pack(lab(hue, 0, tone));
        for (int i = 0; i < 20; i++) {
            float mid = (lo + hi) / 2;
            int c = inGamutOrZero(hue, mid, tone);
            if (c != 0) { best = c; lo = mid; } else { hi = mid; }
        }
        return best;
    }

    /** Rapproche la teinte de 'color' de celle de 'target' (max 15°). */
    public static int harmonize(int color, int target) {
        float[] c = fromColor(color), t = fromColor(target);
        float diff = ((t[0] - c[0] + 540f) % 360f) - 180f;
        float rot = Math.min(Math.abs(diff) * 0.5f, 15f);
        float h = (c[0] + Math.signum(diff) * rot + 360f) % 360f;
        return color(h, c[1], c[2]);
    }

    private static int inGamutOrZero(float h, float c, float l) {
        double[] rgb = lab(h, c, l);
        for (double v : rgb) {
            if (v < -0.001 || v > 1.001) return 0;
        }
        return pack(rgb);
    }

    private static double[] lab(float h, float c, float l) {
        double a = c * Math.cos(Math.toRadians(h));
        double b = c * Math.sin(Math.toRadians(h));
        double fy = (l + 16) / 116, fx = fy + a / 500, fz = fy - b / 200;
        double x = 0.95047 * inv(fx), y = inv(fy), z = 1.08883 * inv(fz);
        return new double[]{
                gam(3.2406 * x - 1.5372 * y - 0.4986 * z),
                gam(-0.9689 * x + 1.8758 * y + 0.0415 * z),
                gam(0.0557 * x - 0.2040 * y + 1.0570 * z)};
    }

    private static int pack(double[] c) {
        return 0xFF000000 | (cl(c[0]) << 16) | (cl(c[1]) << 8) | cl(c[2]);
    }

    private static int cl(double v) {
        return (int) Math.round(Math.max(0, Math.min(1, v)) * 255);
    }

    private static double lin(double v) {
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    private static double gam(double v) {
        return v <= 0.0031308 ? 12.92 * v : 1.055 * Math.pow(v, 1 / 2.4) - 0.055;
    }

    private static double f(double t) {
        return t > 0.008856 ? Math.cbrt(t) : 7.787 * t + 16.0 / 116;
    }

    private static double inv(double t) {
        double t3 = t * t * t;
        return t3 > 0.008856 ? t3 : (t - 16.0 / 116) / 7.787;
    }
}
