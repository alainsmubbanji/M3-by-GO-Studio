package com.gostudio.m3;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * M3 by GO Studio LLC - M3Engine V3
 * Notre propre "DynamicColors" : seed -> palette M3 -> notification.
 */
public final class M3Engine {

    // Modes clair / sombre
    public static final int MODE_SYSTEM = 0;
    public static final int MODE_LIGHT = 1;
    public static final int MODE_DARK = 2;

    private static final int DEFAULT_SEED = 0xFF6750A4;

    private static final String PREFS = "m3_engine";
    private static final String KEY_SEED = "seed";
    private static final String KEY_ACCENT = "accent";
    private static final String KEY_MODE = "mode";

    private static volatile M3Colors colors = new M3Colors();

    private static Context appContext;

    // Valeurs reçues (avant ajustement)
    private static int rawSeed = DEFAULT_SEED;
    private static int rawAccent = DEFAULT_SEED;

    // Valeurs ajustées (utilisées pour la palette)
    private static volatile int seedColor = DEFAULT_SEED;
    private static volatile int accentColor = DEFAULT_SEED;

    private static volatile boolean useCustomColor = false;
    private static volatile boolean useWallpaper = true;
    private static volatile int themeMode = MODE_SYSTEM;

    private static boolean cacheLoaded = false;

    private static WallpaperObserver wallpaperObserver;

    private static final Handler MAIN_HANDLER =
            new Handler(Looper.getMainLooper());

    // Écouteurs permanents (activités, vues, etc.)
    private static final List<OnThemeReadyListener> LISTENERS =
            new CopyOnWriteArrayList<OnThemeReadyListener>();

    private M3Engine() {
    }

    public interface OnThemeReadyListener {
        void onReady(M3Colors colors);
    }

    public interface OnPaletteReadyListener {
        void onReady(WallpaperPalette palette);
        void onError(Exception e);
    }

    // --------------------------------------------------
    // ÉCOUTEURS PERMANENTS
    // --------------------------------------------------

    public static void addThemeListener(OnThemeReadyListener listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static void removeThemeListener(OnThemeReadyListener listener) {
        LISTENERS.remove(listener);
    }

    // --------------------------------------------------
    // INITIALISATION
    // --------------------------------------------------

    public static synchronized void initialize(
            Context context,
            final OnThemeReadyListener listener) {

        if (context == null) {
            notifyReady(listener);
            return;
        }

        appContext = context.getApplicationContext();

        loadThemeMode();

        // 1. Couleur personnalisée enregistrée
        if (M3ColorPickerStorage.hasSavedColor(appContext)) {

            int saved = M3ColorPickerStorage.getSavedColor(
                    appContext,
                    DEFAULT_SEED
            );

            useCustomColor = true;
            useWallpaper = false;

            generateFromSeed(saved, saved);
            notifyReady(listener);
            return;
        }

        // 2. Fond d'écran
        if (useWallpaper) {

            // Dernière palette connue : évite un flash de couleurs
            if (!cacheLoaded) {
                cacheLoaded = true;
                loadCachedSeed();
            }

            analyzeWallpaper(listener);

        } else {

            regenerate();
            notifyReady(listener);
        }
    }

    // --------------------------------------------------
    // ANALYSE DU FOND D'ÉCRAN
    // --------------------------------------------------

    private static void analyzeWallpaper(
            final OnThemeReadyListener listener) {

        if (appContext == null) {
            notifyReady(listener);
            return;
        }

        final WallpaperAnalyzer analyzer =
                new WallpaperAnalyzer(appContext);

        analyzer.analyze(new WallpaperAnalyzer.Callback() {

            @Override
            public void onResult(int seed, int accent) {

                generateFromSeed(seed, accent);
                saveCachedSeed(seed, accent);

                notifyReady(listener);
            }

            @Override
            public void onError(Exception e) {

                // Conserver la palette existante en cas d'erreur
                notifyReady(listener);
            }
        });
    }

    // --------------------------------------------------
    // GÉNÉRATION DE LA PALETTE
    // --------------------------------------------------

    private static synchronized void generateFromSeed(
            int seed,
            int accent) {

        rawSeed = seed;
        rawAccent = accent;

        // Ajuster la couleur de départ
        int adjustedSeed = ColorAdjuster.adjust(seed);

        if (!ColorAnalyzer.isGoodAccent(accent)) {
            accent = adjustedSeed;
        }

        seedColor = adjustedSeed;
        accentColor = ColorAdjuster.adjustAccent(accent);

        // Palette M3 complète (clair ou sombre selon le thème)
        M3Colors generated =
                new PaletteGenerator(seedColor).generate(isDark());

        generated.accent =
                GoTonal.harmonize(accentColor, generated.primary);

        colors = generated;
    }

    /** Régénère la palette avec le dernier seed reçu. */
    private static synchronized void regenerate() {
        generateFromSeed(rawSeed, rawAccent);
    }

    // --------------------------------------------------
    // ANALYSE D'UNE IMAGE BITMAP
    // --------------------------------------------------

    public static void analyzeImage(
            Bitmap bitmap,
            final OnPaletteReadyListener listener) {

        if (bitmap == null) {

            if (listener != null) {
                listener.onError(
                        new IllegalArgumentException(
                                "L'image est introuvable."
                        )
                );
            }

            return;
        }

        ImageColorAnalyzer.analyze(
                bitmap,
                new ImageColorAnalyzer.Callback() {

            @Override
            public void onResult(WallpaperPalette palette) {

                if (palette == null || !palette.isValid()) {

                    if (listener != null) {
                        listener.onError(
                                new Exception("Palette d'image invalide.")
                        );
                    }

                    return;
                }

                if (listener != null) {
                    listener.onReady(palette);
                }
            }

            @Override
            public void onError(Exception e) {

                if (listener != null) {
                    listener.onError(e);
                }
            }
        });
    }

    // --------------------------------------------------
    // APPLIQUER UNE PALETTE EXTRAITE D'UNE IMAGE
    // --------------------------------------------------

    public static void applyImagePalette(
            WallpaperPalette palette,
            OnThemeReadyListener listener) {

        if (palette == null || !palette.isValid()) {
            notifyReady(listener);
            return;
        }

        useCustomColor = false;
        useWallpaper = false;

        generateFromSeed(
                palette.getPrimaryColor(),
                palette.getAccentColor()
        );

        notifyReady(listener);
    }

    // --------------------------------------------------
    // IMAGE -> THÈME EN UN SEUL APPEL
    // --------------------------------------------------

    /**
     * Analyse une image puis applique sa palette au thème.
     *
     * persist = true  : la couleur est enregistrée comme couleur choisie
     *                   et reste après le redémarrage de l'application ;
     * persist = false : valable jusqu'au redémarrage, ou jusqu'à
     *                   useWallpaperColors(true, ...).
     *
     * En cas d'échec, la palette actuelle est conservée et le listener
     * est prévenu avec les couleurs actuelles.
     */
    public static void applyImage(
            Bitmap bitmap,
            final boolean persist,
            final OnThemeReadyListener listener) {

        analyzeImage(bitmap, new OnPaletteReadyListener() {

            @Override
            public void onReady(WallpaperPalette palette) {

                if (persist) {
                    setCustomColor(palette.getPrimaryColor(), listener);
                } else {
                    applyImagePalette(palette, listener);
                }
            }

            @Override
            public void onError(Exception e) {
                notifyReady(listener);
            }
        });
    }

    // --------------------------------------------------
    // COULEUR PERSONNALISÉE
    // --------------------------------------------------

    public static void setCustomColor(
            int color,
            OnThemeReadyListener listener) {

        if (appContext != null) {
            M3ColorPickerStorage.saveColor(appContext, color);
        }

        useCustomColor = true;
        useWallpaper = false;

        generateFromSeed(color, color);

        notifyReady(listener);
    }

    public static void clearCustomColor(
            OnThemeReadyListener listener) {

        if (appContext != null) {
            M3ColorPickerStorage.clearSavedColor(appContext);
        }

        useCustomColor = false;
        useWallpaper = true;

        if (appContext != null) {
            analyzeWallpaper(listener);
        } else {
            notifyReady(listener);
        }
    }

    public static boolean hasCustomColor() {
        return useCustomColor;
    }

    // --------------------------------------------------
    // UTILISATION DES COULEURS DU FOND D'ÉCRAN
    // --------------------------------------------------

    public static void useWallpaperColors(
            boolean enabled,
            OnThemeReadyListener listener) {

        useWallpaper = enabled;

        if (enabled) {

            useCustomColor = false;

            if (appContext != null) {
                M3ColorPickerStorage.clearSavedColor(appContext);
                analyzeWallpaper(listener);
            } else {
                notifyReady(listener);
            }

        } else {

            regenerate();
            notifyReady(listener);
        }
    }

    // --------------------------------------------------
    // OBSERVATION DU FOND D'ÉCRAN
    // --------------------------------------------------

    public static void observeWallpaperChanges(Context context) {

        if (context == null) {
            return;
        }

        appContext = context.getApplicationContext();

        // Un seul observateur à la fois
        if (wallpaperObserver != null) {
            return;
        }

        wallpaperObserver = new WallpaperObserver(appContext);

        wallpaperObserver.setListener(
                new WallpaperObserver.Listener() {

            @Override
            public void onWallpaperChanged() {

                if (useWallpaper && !useCustomColor) {
                    // Les écouteurs permanents sont prévenus
                    refresh(appContext, null);
                }
            }
        });

        // Écoute automatique (Android 8.1+)
        wallpaperObserver.start();
    }

    public static void stopObservingWallpaper() {

        if (wallpaperObserver != null) {
            wallpaperObserver.stop();
            wallpaperObserver = null;
        }
    }

    public static void checkWallpaperChanges() {

        if (wallpaperObserver != null) {
            wallpaperObserver.check();
        }
    }

    // --------------------------------------------------
    // MODE CLAIR / SOMBRE
    // --------------------------------------------------

    public static void setThemeMode(
            int mode,
            OnThemeReadyListener listener) {

        themeMode = mode;

        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putInt(KEY_MODE, mode).apply();
        }

        regenerate();
        notifyReady(listener);
    }

    public static int getThemeMode() {
        return themeMode;
    }

    /** À appeler dans onConfigurationChanged de l'Activity. */
    public static void onConfigurationChanged(
            Context context,
            OnThemeReadyListener listener) {

        if (context != null) {
            appContext = context.getApplicationContext();
        }

        regenerate();
        notifyReady(listener);
    }

    /** true si la palette actuelle est sombre. */
    public static boolean isDark() {

        if (themeMode == MODE_DARK) {
            return true;
        }

        if (themeMode == MODE_LIGHT) {
            return false;
        }

        return appContext != null && isSystemInDarkMode(appContext);
    }

    public static boolean isSystemInDarkMode(Context context) {

        if (context == null) {
            return false;
        }

        int flags = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;

        return flags == Configuration.UI_MODE_NIGHT_YES;
    }

    // --------------------------------------------------
    // APPLICATION AUTOMATIQUE (comme DynamicColors)
    // --------------------------------------------------

    /** Équivalent de DynamicColors.applyToActivitiesIfAvailable. */
    public static void applyToActivitiesIfAvailable(
            android.app.Application application) {

        M3Applier.applyToActivitiesIfAvailable(application);
    }

    /** Applique la palette à une Activity (fenêtre + vues taguées). */
    public static void apply(android.app.Activity activity) {
        M3Applier.apply(activity);
    }

    /** Applique la palette à un arbre de vues (dialog, fragment...). */
    public static void apply(android.view.View root) {
        M3Applier.apply(root, getColors());
    }

    // --------------------------------------------------
    // ACCÈS AUX COULEURS
    // --------------------------------------------------

    public static M3Colors getColors() {

        M3Colors c = colors;

        if (c == null) {
            c = new M3Colors();
            colors = c;
        }

        return c;
    }

    /** D'où vient la couleur de départ (utile pour tester sur plusieurs appareils). */
    public static String getSeedSource() {

        if (useCustomColor) {
            return "couleur choisie";
        }

        if (!useWallpaper) {
            return "image ou palette appliquée";
        }

        return WallpaperAnalyzer.lastSource;
    }

    public static int getSeedColor() {
        return seedColor;
    }

    public static int getAccentColor() {
        return accentColor;
    }

    // --------------------------------------------------
    // ACTUALISATION
    // --------------------------------------------------

    public static void refresh(
            Context context,
            OnThemeReadyListener listener) {

        initialize(context, listener);
    }

    private static void notifyReady(
            final OnThemeReadyListener listener) {

        final M3Colors result = getColors();

        Runnable task = new Runnable() {

            @Override
            public void run() {

                if (listener != null) {
                    listener.onReady(result);
                }

                for (OnThemeReadyListener l : LISTENERS) {
                    if (l != listener) {
                        l.onReady(result);
                    }
                }
            }
        };

        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            MAIN_HANDLER.post(task);
        }
    }

    // --------------------------------------------------
    // STOCKAGE (dernier seed et mode)
    // --------------------------------------------------

    private static SharedPreferences prefs() {

        if (appContext == null) {
            return null;
        }

        return appContext.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    private static void loadThemeMode() {

        SharedPreferences p = prefs();

        if (p != null) {
            themeMode = p.getInt(KEY_MODE, MODE_SYSTEM);
        }
    }

    private static void loadCachedSeed() {

        SharedPreferences p = prefs();

        if (p == null || !p.contains(KEY_SEED)) {
            return;
        }

        generateFromSeed(
                p.getInt(KEY_SEED, DEFAULT_SEED),
                p.getInt(KEY_ACCENT, DEFAULT_SEED)
        );
    }

    private static void saveCachedSeed(int seed, int accent) {

        SharedPreferences p = prefs();

        if (p != null) {
            p.edit()
                    .putInt(KEY_SEED, seed)
                    .putInt(KEY_ACCENT, accent)
                    .apply();
        }
    }
}
