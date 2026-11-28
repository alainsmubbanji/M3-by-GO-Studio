package com.gostudio.m3.components;

import android.content.Context;
import android.widget.EditText;

import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3SearchBar V2 (tailles en dp)
 */
public final class M3SearchBar {

    private M3SearchBar() {
    }

    /** Applique le style M3 SearchBar */
    public static void apply(EditText search, M3Colors colors) {
        style(search, colors, 20, 12);
    }

    /** Mode compact */
    public static void compact(EditText search, M3Colors colors) {
        style(search, colors, 16, 8);
    }

    private static void style(EditText s, M3Colors c, int padH, int padV) {

        if (s == null || c == null) {
            return;
        }

        Context ctx = s.getContext();

        s.setBackground(M3Draw.solid(
                ctx, c.surfaceContainerHigh, M3Draw.R_SEARCH));

        s.setTextColor(M3Draw.states(c.onSurface, M3Draw.content38(c)));
        s.setHintTextColor(c.onSurfaceVariant);
        s.setHighlightColor(ColorUtils.withAlpha(c.primary, 77));
        s.setSingleLine(true);

        s.setPadding(
                M3Draw.dp(ctx, padH),
                M3Draw.dp(ctx, padV),
                M3Draw.dp(ctx, padH),
                M3Draw.dp(ctx, padV));
    }
}
