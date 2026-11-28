package com.gostudio.m3.components;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

import com.gostudio.m3.M3Colors;
import com.gostudio.m3.M3Engine;

/**
 * M3 by GO Studio LLC - M3ListItem V2
 * À appeler dans l'adaptateur (getView / onBindViewHolder).
 */
public final class M3ListItem {

    private M3ListItem() {
    }

    private static void base(View item, M3Colors colors) {

        Context ctx = item.getContext();

        GradientDrawable background =
                M3Draw.solid(ctx, colors.surface, M3Draw.R_LIST);

        item.setBackground(M3Draw.ripple(
                ctx, colors.onSurface, background, M3Draw.R_LIST));
    }

    /** Liste une ligne */
    public static void oneLine(View item, TextView title) {

        M3Colors colors = M3Engine.getColors();

        base(item, colors);
        title.setTextColor(colors.onSurface);
    }

    /** Liste deux lignes */
    public static void twoLine(View item, TextView title, TextView subtitle) {

        M3Colors colors = M3Engine.getColors();

        base(item, colors);
        title.setTextColor(colors.onSurface);
        subtitle.setTextColor(colors.onSurfaceVariant);
    }

    /** Liste trois lignes */
    public static void threeLine(
            View item,
            TextView title,
            TextView subtitle,
            TextView info) {

        M3Colors colors = M3Engine.getColors();

        base(item, colors);
        title.setTextColor(colors.onSurface);
        subtitle.setTextColor(colors.onSurfaceVariant);
        info.setTextColor(colors.onSurfaceVariant);
    }
}
