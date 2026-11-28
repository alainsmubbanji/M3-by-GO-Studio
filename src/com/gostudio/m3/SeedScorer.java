package com.gostudio.m3;

import android.graphics.Bitmap;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * M3 by GO Studio LLC - SeedScorer
 *
 * Choisit la couleur de départ (seed) d'une image comme le fait Material :
 *  1. réduction de l'image et regroupement en 128 couleurs au plus
 *  2. notation de chaque couleur : fréquence de sa teinte (avec ses voisines)
 *     et chroma proche de 48 ; les gris et les teintes rares sont écartés
 *  3. choix de couleurs de teintes bien différentes
 *
 * Aucune dépendance à Material ni à Palette.
 */
public final class SeedScorer {

    private static final int MAX_SIDE = 128;
    private static final int MAX_COLORS = 128;

    private static final float CUTOFF_CHROMA = 5f;
    private static final double CUTOFF_EXCITED_PROPORTION = 0.01;
    private static final double TARGET_CHROMA = 48.0;
    private static final double WEIGHT_PROPORTION = 0.7;
    private static final double WEIGHT_CHROMA_ABOVE = 0.3;
    private static final double WEIGHT_CHROMA_BELOW = 0.1;

    private SeedScorer() {
    }

    // --------------------------------------------------
    // API
    // --------------------------------------------------

    /** Meilleur seed d'une image, ou fallback si elle n'a aucune couleur vive. */
    public static int bestSeed(Bitmap bitmap, int fallback) {

        List<Integer> best = score(bitmap, 1, fallback);

        return best.isEmpty() ? fallback : best.get(0).intValue();
    }

    /** Jusqu'à 'desired' seeds de teintes différentes, du meilleur au moins bon. */
    public static List<Integer> score(Bitmap bitmap, int desired, int fallback) {
        return scoreColors(quantize(bitmap), desired, fallback);
    }

    // --------------------------------------------------
    // 1. RÉDUCTION DE L'IMAGE
    // --------------------------------------------------

    /** Image -> couleurs (au plus 128) avec leur nombre de pixels. */
    public static Map<Integer, Integer> quantize(Bitmap bitmap) {

        if (bitmap == null || bitmap.isRecycled()) {
            return new LinkedHashMap<Integer, Integer>();
        }

        Bitmap work = bitmap;
        Bitmap small = null;
        boolean ownsWork = false;
        boolean ownsSmall = false;

        try {

            // Les bitmaps HARDWARE ne peuvent pas être lus pixel par pixel
            if (Build.VERSION.SDK_INT >= 26
                    && bitmap.getConfig() == Bitmap.Config.HARDWARE) {

                work = bitmap.copy(Bitmap.Config.ARGB_8888, false);
                ownsWork = true;

                if (work == null) {
                    return new LinkedHashMap<Integer, Integer>();
                }
            }

            int w = work.getWidth();
            int h = work.getHeight();

            if (w <= 0 || h <= 0) {
                return new LinkedHashMap<Integer, Integer>();
            }

            small = work;

            int longest = Math.max(w, h);

            if (longest > MAX_SIDE) {

                float scale = MAX_SIDE / (float) longest;

                small = Bitmap.createScaledBitmap(
                        work,
                        Math.max(1, Math.round(w * scale)),
                        Math.max(1, Math.round(h * scale)),
                        true);

                ownsSmall = small != work;
            }

            int sw = small.getWidth();
            int sh = small.getHeight();
            int[] pixels = new int[sw * sh];

            small.getPixels(pixels, 0, sw, 0, 0, sw, sh);

            return quantizePixels(pixels);

        } finally {

            if (ownsSmall && small != null && !small.isRecycled()) {
                small.recycle();
            }

            if (ownsWork && work != null && !work.isRecycled()) {
                work.recycle();
            }
        }
    }

    /**
     * Pixels ARGB -> au plus 128 couleurs moyennes avec leur population.
     * Les pixels transparents sont ignorés.
     */
    public static Map<Integer, Integer> quantizePixels(int[] pixels) {

        final int[] count = new int[32768];
        int[] sumR = new int[32768];
        int[] sumG = new int[32768];
        int[] sumB = new int[32768];

        if (pixels != null) {

            for (int i = 0; i < pixels.length; i++) {

                int p = pixels[i];

                if ((p >>> 24) < 128) {
                    continue;
                }

                int r = (p >> 16) & 255;
                int g = (p >> 8) & 255;
                int b = p & 255;

                // 5 bits par canal : 32 768 groupes de couleurs proches
                int key = ((r >> 3) << 10) | ((g >> 3) << 5) | (b >> 3);

                count[key]++;
                sumR[key] += r;
                sumG[key] += g;
                sumB[key] += b;
            }
        }

        List<Integer> keys = new ArrayList<Integer>();

        for (int k = 0; k < count.length; k++) {
            if (count[k] > 0) {
                keys.add(Integer.valueOf(k));
            }
        }

        // Les groupes les plus peuplés d'abord
        Collections.sort(keys, new Comparator<Integer>() {

            @Override
            public int compare(Integer a, Integer b) {
                return Integer.compare(count[b.intValue()], count[a.intValue()]);
            }
        });

        Map<Integer, Integer> result = new LinkedHashMap<Integer, Integer>();

        int limit = Math.min(MAX_COLORS, keys.size());

        for (int i = 0; i < limit; i++) {

            int k = keys.get(i).intValue();
            int n = count[k];

            int color = 0xFF000000
                    | ((sumR[k] / n) << 16)
                    | ((sumG[k] / n) << 8)
                    | (sumB[k] / n);

            Integer old = result.get(Integer.valueOf(color));

            result.put(Integer.valueOf(color),
                    Integer.valueOf((old == null ? 0 : old.intValue()) + n));
        }

        return result;
    }

    // --------------------------------------------------
    // 2. NOTATION
    // --------------------------------------------------

    private static final class Candidate {

        final int color;
        final int hue;
        final float chroma;
        final int population;

        Candidate(int color, int hue, float chroma, int population) {
            this.color = color;
            this.hue = hue;
            this.chroma = chroma;
            this.population = population;
        }
    }

    private static final class Scored {

        final int color;
        final int hue;
        final double score;

        Scored(int color, int hue, double score) {
            this.color = color;
            this.hue = hue;
            this.score = score;
        }
    }

    /**
     * Couleurs + population -> seeds de teintes différentes.
     * Utilisable aussi avec WallpaperColors.getAllColors() (Android 12+).
     */
    public static List<Integer> scoreColors(
            Map<Integer, Integer> colorsToPopulation,
            int desired,
            int fallback) {

        if (desired < 1) {
            desired = 1;
        }

        List<Integer> result = new ArrayList<Integer>();

        // 1. Teinte de chaque couleur et population par teinte
        List<Candidate> candidates = new ArrayList<Candidate>();
        double[] huePopulation = new double[360];
        double total = 0;

        if (colorsToPopulation != null) {

            for (Map.Entry<Integer, Integer> e : colorsToPopulation.entrySet()) {

                if (e.getKey() == null || e.getValue() == null
                        || e.getValue().intValue() <= 0) {
                    continue;
                }

                int color = 0xFF000000 | e.getKey().intValue();
                int population = e.getValue().intValue();

                float[] lch = GoTonal.fromColor(color);

                int hue = ((int) Math.floor(lch[0]) % 360 + 360) % 360;

                candidates.add(new Candidate(color, hue, lch[1], population));

                huePopulation[hue] += population;
                total += population;
            }
        }

        if (total <= 0) {
            result.add(Integer.valueOf(fallback));
            return result;
        }

        // 2. Une teinte est "excitée" par ses voisines (-14 à +15 degrés)
        double[] hueExcited = new double[360];

        for (int hue = 0; hue < 360; hue++) {

            double proportion = huePopulation[hue] / total;

            for (int i = hue - 14; i < hue + 16; i++) {
                hueExcited[((i % 360) + 360) % 360] += proportion;
            }
        }

        // 3. Notes : fréquence de la teinte + chroma proche de la cible
        List<Scored> scored = new ArrayList<Scored>();

        for (Candidate c : candidates) {

            double proportion = hueExcited[c.hue];

            if (c.chroma < CUTOFF_CHROMA
                    || proportion <= CUTOFF_EXCITED_PROPORTION) {
                continue;
            }

            double proportionScore = proportion * 100.0 * WEIGHT_PROPORTION;

            double chromaWeight = c.chroma < TARGET_CHROMA
                    ? WEIGHT_CHROMA_BELOW
                    : WEIGHT_CHROMA_ABOVE;

            double chromaScore = (c.chroma - TARGET_CHROMA) * chromaWeight;

            scored.add(new Scored(c.color, c.hue, proportionScore + chromaScore));
        }

        Collections.sort(scored, new Comparator<Scored>() {

            @Override
            public int compare(Scored a, Scored b) {
                return Double.compare(b.score, a.score);
            }
        });

        // 4. Teintes bien différentes : l'écart exigé baisse de 90 à 15 degrés
        List<Scored> chosen = new ArrayList<Scored>();

        for (int difference = 90; difference >= 15; difference--) {

            chosen.clear();

            for (Scored s : scored) {

                boolean duplicate = false;

                for (Scored other : chosen) {

                    if (hueDifference(s.hue, other.hue) < difference) {
                        duplicate = true;
                        break;
                    }
                }

                if (!duplicate) {
                    chosen.add(s);
                }

                if (chosen.size() >= desired) {
                    break;
                }
            }

            if (chosen.size() >= desired) {
                break;
            }
        }

        for (Scored s : chosen) {
            result.add(Integer.valueOf(s.color));
        }

        if (result.isEmpty()) {
            result.add(Integer.valueOf(fallback));
        }

        return result;
    }

    private static int hueDifference(int a, int b) {

        int d = Math.abs(a - b);

        return Math.min(d, 360 - d);
    }
}
