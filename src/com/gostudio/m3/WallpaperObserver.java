package com.gostudio.m3;

import android.annotation.TargetApi;
import android.app.WallpaperColors;
import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

/**
 * M3 by GO Studio LLC - WallpaperObserver V2
 *
 * - Android 8.1+ : écoute automatique (OnColorsChangedListener)
 * - Android 7.0+ : check() compare l'identifiant du fond d'écran
 * - Plus ancien : seuls les fonds d'écran animés sont détectés
 */
public class WallpaperObserver {

    private static final long DEBOUNCE_MS = 300;

    private final WallpaperManager wallpaperManager;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private int lastWallpaperId = -1;
    private boolean started = false;
    private Object colorsListener;

    public interface Listener {
        void onWallpaperChanged();
    }

    private Listener listener;

    private final Runnable notifyTask = new Runnable() {
        @Override
        public void run() {
            if (listener != null) {
                listener.onWallpaperChanged();
            }
        }
    };

    public WallpaperObserver(Context context) {
        wallpaperManager = WallpaperManager.getInstance(
                context.getApplicationContext());
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /** Démarre l'écoute automatique (API 27+). */
    public void start() {

        if (started) {
            return;
        }

        started = true;
        lastWallpaperId = currentId();

        if (Build.VERSION.SDK_INT >= 27) {
            try {
                colorsListener = Api27.register(this);
            } catch (Exception e) {
                colorsListener = null;
            }
        }
    }

    /** Arrête l'écoute. */
    public void stop() {

        if (!started) {
            return;
        }

        started = false;
        mainHandler.removeCallbacks(notifyTask);

        if (Build.VERSION.SDK_INT >= 27 && colorsListener != null) {
            try {
                Api27.unregister(this, colorsListener);
            } catch (Exception e) {
                // ignoré
            }
        }

        colorsListener = null;
    }

    /**
     * Vérifie si le fond d'écran a changé
     * (à appeler dans onResume si start() n'est pas disponible).
     */
    public void check() {

        int currentId = currentId();

        if (lastWallpaperId == -1) {
            lastWallpaperId = currentId;
            return;
        }

        if (currentId != lastWallpaperId) {
            dispatchChanged();
        }
    }

    private void dispatchChanged() {

        lastWallpaperId = currentId();

        // Regroupe les notifications rapprochées (système + écran verrouillé)
        mainHandler.removeCallbacks(notifyTask);
        mainHandler.postDelayed(notifyTask, DEBOUNCE_MS);
    }

    private int currentId() {

        try {

            if (Build.VERSION.SDK_INT >= 24) {
                return wallpaperManager.getWallpaperId(
                        WallpaperManager.FLAG_SYSTEM);
            }

            WallpaperInfo info = wallpaperManager.getWallpaperInfo();

            return info != null
                    ? info.getServiceName().hashCode()
                    : 0;

        } catch (Exception e) {
            return 0;
        }
    }

    @TargetApi(27)
    private static final class Api27 {

        static Object register(final WallpaperObserver observer) {

            WallpaperManager.OnColorsChangedListener l =
                    new WallpaperManager.OnColorsChangedListener() {

                @Override
                public void onColorsChanged(
                        WallpaperColors colors,
                        int which) {

                    if ((which & WallpaperManager.FLAG_SYSTEM) != 0) {
                        observer.dispatchChanged();
                    }
                }
            };

            observer.wallpaperManager.addOnColorsChangedListener(
                    l,
                    observer.mainHandler
            );

            return l;
        }

        static void unregister(WallpaperObserver observer, Object l) {

            observer.wallpaperManager.removeOnColorsChangedListener(
                    (WallpaperManager.OnColorsChangedListener) l
            );
        }
    }
}
