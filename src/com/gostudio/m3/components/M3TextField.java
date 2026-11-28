package com.gostudio.m3.components;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.widget.EditText;

import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3TextField V2
 * États : désactivé, focus (contour principal), normal. Tailles en dp.
 */
public final class M3TextField {

    private M3TextField() {
    }

    /** Champ rempli M3 */
    public static void filled(EditText e, M3Colors c) {

        if (e == null || c == null) {
            return;
        }

        Context ctx = e.getContext();
        ColorStateList fill = ColorStateList.valueOf(c.surfaceContainerHigh);

        StateListDrawable bg = new StateListDrawable();

        bg.addState(
                new int[]{-android.R.attr.state_enabled},
                M3Draw.solid(ctx, M3Draw.container12(c), M3Draw.R_FIELD));

        bg.addState(
                new int[]{android.R.attr.state_focused},
                M3Draw.shape(ctx, fill, M3Draw.R_FIELD,
                        ColorStateList.valueOf(c.primary), 2f));

        bg.addState(
                new int[]{},
                M3Draw.shape(ctx, fill, M3Draw.R_FIELD, null, 0));

        finish(e, c, bg);
    }

    /** Champ avec contour M3 */
    public static void outlined(EditText e, M3Colors c) {

        if (e == null || c == null) {
            return;
        }

        Context ctx = e.getContext();
        ColorStateList clear = ColorStateList.valueOf(Color.TRANSPARENT);

        StateListDrawable bg = new StateListDrawable();

        bg.addState(
                new int[]{-android.R.attr.state_enabled},
                M3Draw.shape(ctx, clear, M3Draw.R_FIELD,
                        ColorStateList.valueOf(M3Draw.container12(c)), 1f));

        bg.addState(
                new int[]{android.R.attr.state_focused},
                M3Draw.shape(ctx, clear, M3Draw.R_FIELD,
                        ColorStateList.valueOf(c.primary), 2f));

        bg.addState(
                new int[]{},
                M3Draw.shape(ctx, clear, M3Draw.R_FIELD,
                        ColorStateList.valueOf(c.outline), 1f));

        finish(e, c, bg);
    }

    private static void finish(EditText e, M3Colors c, Drawable bg) {

        Context ctx = e.getContext();

        e.setBackground(bg);
        e.setTextColor(M3Draw.states(c.onSurface, M3Draw.content38(c)));
        e.setHintTextColor(c.onSurfaceVariant);
        e.setHighlightColor(ColorUtils.withAlpha(c.primary, 77));

        e.setPadding(
                M3Draw.dp(ctx, 16),
                M3Draw.dp(ctx, 12),
                M3Draw.dp(ctx, 16),
                M3Draw.dp(ctx, 12));
    }
}
