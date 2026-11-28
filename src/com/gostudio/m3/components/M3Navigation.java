package com.gostudio.m3.components;

import android.content.res.ColorStateList;

import com.google.android.material.navigation.NavigationBarView;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3Navigation V2
 * L'élément sélectionné a maintenant sa propre couleur et son indicateur.
 */
public final class M3Navigation {

    private M3Navigation() {
    }

    /** Navigation Bar M3 */
    public static void apply(NavigationBarView nav, M3Colors c) {
        style(nav, c, c.onSecondaryContainer, c.onSurface);
    }

    /** Navigation avec couleur principale pour l'élément actif */
    public static void primary(NavigationBarView nav, M3Colors c) {
        style(nav, c, c.primary, c.primary);
    }

    private static void style(
            NavigationBarView nav,
            M3Colors c,
            int activeIcon,
            int activeText) {

        if (nav == null || c == null) {
            return;
        }

        nav.setBackgroundTintList(
                ColorStateList.valueOf(c.surfaceContainer));

        nav.setItemIconTintList(
                M3Draw.checkedPair(activeIcon, c.onSurfaceVariant));

        nav.setItemTextColor(
                M3Draw.checkedPair(activeText, c.onSurfaceVariant));

        nav.setItemActiveIndicatorColor(
                ColorStateList.valueOf(c.secondaryContainer));
    }
}
