package com.gostudio.m3.components;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;

import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - outils communs des composants.
 * Tous les rayons sont en dp : ajustez les constantes ici.
 */
public final class M3Draw {

    public static final float R_PILL = 1000f;
    public static final float R_CARD = 28f;
    public static final float R_FIELD = 24f;
    public static final float R_SEARCH = 50f;
    public static final float R_LIST = 30f;
    public static final float R_DRAWER = 28f;
    public static final float R_FAB = 28f;
    public static final float R_CHIP = 50f;
    public static final float R_PROGRESS = 50f;
    public static final float R_DIALOG = 28f;

    /** Opacité de l'état pressé (12 %). */
    public static final int ALPHA_PRESSED = 31;

    private M3Draw() {
    }

    public static int dp(Context ctx, float value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    /** Contenu désactivé : onSurface à 38 %. */
    public static int content38(M3Colors c) {
        return ColorUtils.withAlpha(c.onSurface, 97);
    }

    /** Conteneur désactivé : onSurface à 12 %. */
    public static int container12(M3Colors c) {
        return ColorUtils.withAlpha(c.onSurface, 31);
    }

    public static ColorStateList states(int enabled, int disabled) {
        return new ColorStateList(
                new int[][]{
                        new int[]{-android.R.attr.state_enabled},
                        new int[]{}
                },
                new int[]{disabled, enabled});
    }

    public static ColorStateList checkable(int disabled, int checked, int unchecked) {
        return new ColorStateList(
                new int[][]{
                        new int[]{-android.R.attr.state_enabled},
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{disabled, checked, unchecked});
    }

    public static ColorStateList checkedPair(int checked, int unchecked) {
        return new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{checked, unchecked});
    }

    public static GradientDrawable shape(
            Context ctx,
            ColorStateList fill,
            float radiusDp,
            ColorStateList stroke,
            float strokeDp) {

        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(ctx, radiusDp));

        if (stroke != null && strokeDp > 0) {
            d.setStroke(Math.max(1, dp(ctx, strokeDp)), stroke);
        }

        return d;
    }

    public static GradientDrawable solid(Context ctx, int color, float radiusDp) {
        return shape(ctx, ColorStateList.valueOf(color), radiusDp, null, 0);
    }

    /** Ajoute un effet ripple (limité à la forme) autour d'un fond. */
    public static Drawable ripple(
            Context ctx,
            int baseColor,
            Drawable content,
            float radiusDp) {

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(ctx, radiusDp));

        return new RippleDrawable(
                ColorStateList.valueOf(
                        ColorUtils.withAlpha(baseColor, ALPHA_PRESSED)),
                content,
                mask);
    }
}
