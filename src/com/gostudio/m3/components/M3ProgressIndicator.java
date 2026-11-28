package com.gostudio.m3.components;

import com.google.android.material.loadingindicator.LoadingIndicator;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3ProgressIndicator V2
 */
public final class M3ProgressIndicator {

    private M3ProgressIndicator() {
    }

    /** Progress circulaire Material */
    public static void circular(CircularProgressIndicator progress, M3Colors c) {

        progress.setIndicatorColor(c.primary);
        progress.setTrackColor(c.surfaceVariant);
        progress.setTrackCornerRadius(
                M3Draw.dp(progress.getContext(), M3Draw.R_PROGRESS));
    }

    /** Progress linéaire Material */
    public static void linear(LinearProgressIndicator progress, M3Colors c) {

        progress.setIndicatorColor(c.primary);
        progress.setTrackColor(c.surfaceVariant);
        progress.setTrackCornerRadius(
                M3Draw.dp(progress.getContext(), M3Draw.R_PROGRESS));
    }

    /**
     * Indicateur de chargement.
     * (L'ancien fond teinté en primary rendait l'indicateur invisible.)
     */
    public static void circularloading(LoadingIndicator progress, M3Colors c) {
        progress.setIndicatorColor(c.primary);
    }

    /** Définir une progression */
    public static void setProgress(LinearProgressIndicator progress, int value) {
        progress.setProgressCompat(value, true);
    }
}
