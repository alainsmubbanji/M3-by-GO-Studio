package com.gostudio.m3.components;

import android.content.res.ColorStateList;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3FAB V2
 */
public final class M3FAB {

    private M3FAB() {
    }

    /** FAB principal M3 */
    public static void apply(FloatingActionButton fab, M3Colors colors) {
        style(fab, colors.primary, colors.onPrimary);
    }

    /** FAB secondaire */
    public static void secondary(FloatingActionButton fab, M3Colors colors) {
        style(fab, colors.secondaryContainer, colors.onSecondaryContainer);
    }

    private static void style(FloatingActionButton fab, int bg, int fg) {

        if (fab == null) {
            return;
        }

        fab.setBackgroundTintList(ColorStateList.valueOf(bg));
        fab.setImageTintList(ColorStateList.valueOf(fg));
        fab.setRippleColor(ColorUtils.withAlpha(fg, M3Draw.ALPHA_PRESSED));
        fab.setElevation(M3Draw.dp(fab.getContext(), 6));

        fab.setShapeAppearanceModel(
                fab.getShapeAppearanceModel()
                        .toBuilder()
                        .setAllCornerSizes(
                                M3Draw.dp(fab.getContext(), M3Draw.R_FAB))
                        .build());
    }

    /** Animation apparition */
    public static void show(FloatingActionButton fab) {

        fab.setAlpha(0f);
        fab.setScaleX(0.7f);
        fab.setScaleY(0.7f);

        fab.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(250)
                .start();
    }

    /** Cache avec animation */
    public static void hide(FloatingActionButton fab) {

        fab.animate()
                .alpha(0f)
                .scaleX(0.7f)
                .scaleY(0.7f)
                .setDuration(200)
                .start();
    }
}
