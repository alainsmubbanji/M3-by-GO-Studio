package com.gostudio.m3.components;

import android.view.View;

import com.google.android.material.snackbar.Snackbar;
import com.gostudio.m3.M3Colors;
import com.gostudio.m3.M3Engine;

/**
 * M3 by GO Studio LLC - M3Snackbar
 *
 * Couleurs Material 3 : fond inverseSurface, texte inverseOnSurface,
 * action inversePrimary.
 */
public final class M3Snackbar {

    private M3Snackbar() {
    }

    /** Crée une snackbar déjà colorée (à afficher avec .show()). */
    public static Snackbar make(View anchor, CharSequence text, int duration) {

        Snackbar snackbar = Snackbar.make(anchor, text, duration);

        style(snackbar, M3Engine.getColors());

        return snackbar;
    }

    /** Colore une snackbar existante. */
    public static void style(Snackbar snackbar, M3Colors c) {

        if (snackbar == null || c == null) {
            return;
        }

        snackbar.setBackgroundTint(c.inverseSurface);
        snackbar.setTextColor(c.inverseOnSurface);
        snackbar.setActionTextColor(c.inversePrimary);
    }

    /** Affiche un message court. */
    public static void show(View anchor, CharSequence text) {
        make(anchor, text, Snackbar.LENGTH_SHORT).show();
    }

    /** Affiche un message avec une action (par exemple « Annuler »). */
    public static void show(
            View anchor,
            CharSequence text,
            CharSequence actionLabel,
            View.OnClickListener action) {

        Snackbar snackbar = make(anchor, text, Snackbar.LENGTH_LONG);

        snackbar.setAction(actionLabel, action);
        snackbar.show();
    }
}
