package com.gostudio.m3.components;

import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import com.google.android.material.appbar.MaterialToolbar;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3TopBar V2
 * Colore aussi le titre, l'icône de navigation, le menu et l'overflow.
 */
public final class M3TopBar {

    private M3TopBar() {
    }

    /** Top Bar simple M3 (sans TextView de titre séparé) */
    public static void apply(MaterialToolbar toolbar, M3Colors colors) {
        apply(toolbar, null, colors);
    }

    /** Top Bar simple M3 */
    public static void apply(
            MaterialToolbar toolbar,
            TextView title,
            M3Colors colors) {

        style(toolbar, title, colors, colors.surface);
    }

    /** Top Bar avec surface élevée */
    public static void elevated(
            MaterialToolbar toolbar,
            TextView title,
            M3Colors colors) {

        style(toolbar, title, colors, colors.surfaceContainer);
    }

    /** Titre centré */
    public static void centerTitle(TextView title) {
        title.setGravity(Gravity.CENTER);
    }

    private static void style(
            MaterialToolbar tb,
            TextView title,
            M3Colors c,
            int background) {

        if (tb == null || c == null) {
            return;
        }

        tb.setBackgroundColor(background);
        tb.setTitleTextColor(c.onSurface);
        tb.setSubtitleTextColor(c.onSurfaceVariant);
        tb.setNavigationIconTint(c.onSurface);

        if (title != null) {
            title.setTextColor(c.onSurface);
        }

        tint(tb.getOverflowIcon(), c.onSurfaceVariant);

        Menu menu = tb.getMenu();

        if (menu != null) {

            for (int i = 0; i < menu.size(); i++) {

                MenuItem item = menu.getItem(i);

                if (item != null) {
                    tint(item.getIcon(), c.onSurfaceVariant);
                }
            }
        }
    }

    private static void tint(Drawable icon, int color) {

        if (icon != null) {
            icon.mutate().setTint(color);
        }
    }
}
