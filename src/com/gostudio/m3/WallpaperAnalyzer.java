package com.gostudio.m3;

import android.annotation.TargetApi;
import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;

/**
 * M3 by GO Studio LLC - WallpaperAnalyzer V2
 *
 * 1. Android 8.1+ : couleurs fournies par le système (sans permission)
 * 2. Sinon : analyse du bitmap avec AndroidX Palette
 */
public class WallpaperAnalyzer {

    private static final int DEFAULT_SEED = 0xFF6750A4;
    private static final int MAX_SIDE = 128;

    /** Origine du dernier seed calculé (affichée par M3Engine.getSeedSource). */
    public static volatile String lastSource = "aucune";

    private final Context context;

    public WallpaperAnalyzer(Context context) {
        this.context = context.getApplicationContext();
    }

    public interface Callback {
        void onResult(int seedColor, int accentColor);
        void onError(Exception e);
    }

    public void analyze(final Callback callback) {

        new Thread(new Runnable() {

            @Override
            public void run() {

                Bitmap bitmap = null;

                try {

                    // 1. Couleurs système (API 27+)
                    if (Build.VERSION.SDK_INT >= 27
                            && analyzeSystemColors(callback)) {
                        return;
                    }

                    // 2. Analyse du bitmap
                    bitmap = getWallpaperBitmap();

                    if (bitmap == null) {
                        lastSource = "fond d'écran illisible (permission refusée ?)";
                        callback.onError(new Exception("Wallpaper unavailable"));
                        return;
                    }

                    // Même analyse que pour une image (ImageColorAnalyzer),
                    // déjà dans un thread : version synchrone
                    WallpaperPalette result =
                            ImageColorAnalyzer.analyzeSync(bitmap);

                    if (result == null) {
                        lastSource = "fond d'écran illisible";
                        callback.onError(new Exception("Wallpaper unreadable"));
                        return;
                    }

                    lastSource = "bitmap du fond d'écran + SeedScorer";

                    callback.onResult(
                            result.getPrimaryColor(),
                            result.getAccentColor());

                } catch (Exception e) {

                    lastSource = "erreur : " + e;
                    callback.onError(e);

                } finally {

                    if (bitmap != null && !bitmap.isRecycled()) {
                        bitmap.recycle();
                    }
                }
            }

        }).start();
    }

    /**
     * Utilise WallpaperColors (le même point de départ que DynamicColors).
     * Retourne true si le résultat a été envoyé au callback.
     */
    @TargetApi(27)
    private boolean analyzeSystemColors(Callback callback) {

        try {

            WallpaperColors wc = WallpaperManager.getInstance(context)
                    .getWallpaperColors(WallpaperManager.FLAG_SYSTEM);

            if (wc == null || wc.getPrimaryColor() == null) {
                return false;
            }

            int seed = wc.getPrimaryColor().toArgb();
            lastSource = "WallpaperColors (couleur principale du système)";

            // Android 12+ : même notation que le système (Score)
            if (Build.VERSION.SDK_INT >= 31) {
                seed = scoredSeed(wc, seed);
            }
            int accent = wc.getSecondaryColor() != null
                    ? wc.getSecondaryColor().toArgb()
                    : seed;

            // Fond d'écran presque gris : préférer une couleur plus vive
            if (GoTonal.fromColor(seed)[1] < 8f) {

                if (wc.getSecondaryColor() != null
                        && GoTonal.fromColor(accent)[1] >= 15f) {
                    seed = accent;

                } else if (wc.getTertiaryColor() != null) {
                    int t = wc.getTertiaryColor().toArgb();
                    if (GoTonal.fromColor(t)[1] >= 15f) {
                        seed = t;
                    }
                }
            }

            callback.onResult(0xFF000000 | seed, 0xFF000000 | accent);
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * WallpaperColors.getAllColors() n'est pas dans le SDK public : on
     * l'appelle par réflexion. Retourne null si elle est absente ou bloquée
     * par le système (on garde alors la couleur principale).
     */
    @SuppressWarnings("unchecked")
    private static java.util.Map<Integer, Integer> allColors(WallpaperColors wc) {

        try {

            Object result = WallpaperColors.class
                    .getMethod("getAllColors")
                    .invoke(wc);

            if (result instanceof java.util.Map) {
                return (java.util.Map<Integer, Integer>) result;
            }

        } catch (Throwable ignored) {
            // méthode absente ou bloquée : repli sur la couleur principale
        }

        return null;
    }

    /** Note toutes les couleurs du fond d'écran (Android 12+). */
    @TargetApi(31)
    private static int scoredSeed(WallpaperColors wc, int fallback) {

        try {

            java.util.Map<Integer, Integer> all = allColors(wc);

            if (all == null || all.isEmpty()) {
                lastSource = "WallpaperColors (couleur principale ; getAllColors indisponible)";
                return fallback;
            }

            long total = 0;

            for (Integer value : all.values()) {
                if (value != null) {
                    total += value.intValue();
                }
            }

            if (total <= 0) {
                return fallback;
            }

            java.util.List<Integer> best =
                    SeedScorer.scoreColors(all, 4, DEFAULT_SEED);

            if (best.isEmpty()) {
                return fallback;
            }

            lastSource = "WallpaperColors.getAllColors + SeedScorer";

            return best.get(0).intValue();

        } catch (Exception e) {
            return fallback;
        }
    }

    /**
     * Dessine le fond d'écran dans un petit bitmap neuf
     * (l'original n'est jamais modifié ni recyclé).
     */
    private Bitmap getWallpaperBitmap() {

        Drawable drawable;

        try {
            drawable = WallpaperManager.getInstance(context).getDrawable();
        } catch (SecurityException e) {
            // Android 13+ : accès refusé sans permission
            return null;
        }

        if (drawable == null) {
            return null;
        }

        int iw = drawable.getIntrinsicWidth();
        int ih = drawable.getIntrinsicHeight();

        int w = MAX_SIDE;
        int h = MAX_SIDE;

        if (iw > 0 && ih > 0) {
            float scale = Math.min(1f, MAX_SIDE / (float) Math.max(iw, ih));
            w = Math.max(1, Math.round(iw * scale));
            h = Math.max(1, Math.round(ih * scale));
        }

        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        drawable.setBounds(0, 0, w, h);
        drawable.draw(canvas);

        return bitmap;
    }
}
