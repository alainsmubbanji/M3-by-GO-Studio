package com.gostudio.m3;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * M3 by GO Studio LLC - M3ColorPickerStorage V2
 */
public final class M3ColorPickerStorage {

    private static final String PREF_NAME = "m3_color_picker";
    private static final String KEY_SAVED_COLOR = "saved_color";

    private M3ColorPickerStorage() {
        // Classe utilitaire : aucune instance nécessaire.
    }

    /** Enregistre la couleur sélectionnée (toujours opaque). */
    public static void saveColor(Context context, int color) {

        if (context == null) {
            return;
        }

        getPreferences(context)
                .edit()
                .putInt(KEY_SAVED_COLOR, 0xFF000000 | color)
                .apply();
    }

    /** Récupère la couleur enregistrée, ou defaultColor. */
    public static int getSavedColor(Context context, int defaultColor) {

        if (context == null) {
            return defaultColor;
        }

        SharedPreferences preferences = getPreferences(context);

        if (!preferences.contains(KEY_SAVED_COLOR)) {
            return defaultColor;
        }

        return preferences.getInt(KEY_SAVED_COLOR, defaultColor);
    }

    /** Indique si une couleur a été enregistrée. */
    public static boolean hasSavedColor(Context context) {

        if (context == null) {
            return false;
        }

        return getPreferences(context).contains(KEY_SAVED_COLOR);
    }

    /** Supprime uniquement la couleur enregistrée. */
    public static void clearSavedColor(Context context) {

        if (context == null) {
            return;
        }

        getPreferences(context)
                .edit()
                .remove(KEY_SAVED_COLOR)
                .apply();
    }

    /** Supprime toutes les préférences de ce sélecteur. */
    public static void clearAll(Context context) {

        if (context == null) {
            return;
        }

        getPreferences(context)
                .edit()
                .clear()
                .apply();
    }

    private static SharedPreferences getPreferences(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}
