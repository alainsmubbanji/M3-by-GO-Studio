package com.gostudio.m3;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.palette.graphics.Palette;

import java.util.List;

/**
 * Analyse les couleurs d'une image.
 *
 * M3 by GO Studio LLC - V2
 */
public final class ImageColorAnalyzer {

    public static final int DEFAULT_SEED = 0xFF6750A4;

    private ImageColorAnalyzer() {
        // Empêche l'instanciation
    }

    public interface Callback {
        void onResult(WallpaperPalette palette);
        void onError(Exception e);
    }

    /**
     * Analyse une image et extrait sa palette (callback sur le thread principal).
     */
    public static void analyze(final Bitmap bitmap, final Callback callback) {

        if (bitmap == null || bitmap.isRecycled()) {
            if (callback != null) {
                callback.onError(new Exception("Bitmap unavailable"));
            }
            return;
        }

        final Handler main = new Handler(Looper.getMainLooper());

        new Thread(new Runnable() {

            @Override
            public void run() {

                try {

                    final WallpaperPalette result = analyzeSync(bitmap);

                    if (result == null) {
                        throw new Exception("Bitmap unreadable");
                    }

                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) {
                                callback.onResult(result);
                            }
                        }
                    });

                } catch (final Exception e) {

                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) {
                                callback.onError(e);
                            }
                        }
                    });
                }
            }

        }).start();
    }

    /**
     * Analyse synchrone : à appeler hors du thread principal.
     * C'est l'unique endroit où une image devient une palette ; elle est
     * utilisée par analyze() (images) et par WallpaperAnalyzer (fond d'écran).
     *
     * Retourne null si le bitmap est inutilisable.
     */
    public static WallpaperPalette analyzeSync(Bitmap bitmap) {

        if (bitmap == null || bitmap.isRecycled()) {
            return null;
        }

        Bitmap source = toSoftwareBitmap(bitmap);

        if (source == null) {
            return null;
        }

        Palette palette = Palette.from(source)
                .maximumColorCount(24)
                .generate();

        // Seed noté comme Material (fréquence + chroma)
        int seed = SeedScorer.bestSeed(source, DEFAULT_SEED);

        int accent = pickAccent(palette, seed);

        return new WallpaperPalette(
                palette.getDominantColor(seed),
                palette.getVibrantColor(seed),
                palette.getDarkVibrantColor(seed),
                palette.getLightVibrantColor(seed),
                palette.getMutedColor(seed),
                accent,
                seed
        );
    }

    /**
     * Ancienne version simplifiée, remplacée par SeedScorer.bestSeed.
     * Conservée pour compatibilité.
     *
     * Choisit la meilleure couleur de départ (seed) : écarte les gris
     * et les couleurs trop rares, puis favorise les couleurs
     * fréquentes et colorées (principe du Score de Material).
     */
    public static int pickSeed(Palette palette, int fallback) {

        if (palette == null) {
            return fallback;
        }

        List<Palette.Swatch> swatches = palette.getSwatches();

        if (swatches == null || swatches.isEmpty()) {
            return fallback;
        }

        long total = 0;
        for (Palette.Swatch s : swatches) {
            total += s.getPopulation();
        }

        if (total <= 0) {
            return palette.getDominantColor(fallback);
        }

        boolean found = false;
        int best = fallback;
        double bestScore = -1e9;

        for (Palette.Swatch s : swatches) {

            float[] lch = GoTonal.fromColor(s.getRgb());
            double share = s.getPopulation() / (double) total;

            if (lch[1] < 5f || share < 0.01) {
                continue;
            }

            double chromaScore = (lch[1] - 48f) * (lch[1] < 48f ? 0.1 : 0.3);
            double score = share * 100.0 * 0.7 + chromaScore;

            if (score > bestScore) {
                bestScore = score;
                best = s.getRgb();
                found = true;
            }
        }

        return found ? (0xFF000000 | best) : palette.getDominantColor(fallback);
    }

    /**
     * Choisit une couleur d'accent colorée, différente d'un gris.
     */
    public static int pickAccent(Palette palette, int seed) {

        if (palette == null) {
            return seed;
        }

        int[] candidates = {
                palette.getVibrantColor(0),
                palette.getLightVibrantColor(0),
                palette.getMutedColor(0),
                palette.getDarkVibrantColor(0)
        };

        for (int c : candidates) {
            if (c != 0
                    && ColorAnalyzer.isGoodAccent(c)
                    && GoTonal.fromColor(c)[1] >= 20f) {
                return c;
            }
        }

        return seed;
    }

    /** Palette ne sait pas lire les bitmaps HARDWARE : on les copie. */
    private static Bitmap toSoftwareBitmap(Bitmap bitmap) {
        try {
            if (Build.VERSION.SDK_INT >= 26
                    && bitmap.getConfig() == Bitmap.Config.HARDWARE) {
                return bitmap.copy(Bitmap.Config.ARGB_8888, false);
            }
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }
}
