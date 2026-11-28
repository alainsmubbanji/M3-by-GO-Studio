package com.gostudio.m3.components.navigation;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;

import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.gostudio.m3.M3Colors;
import com.gostudio.m3.M3Engine;
import com.gostudio.m3.components.M3Draw;

/**
 * M3 by GO Studio LLC - M3NavigationDrawer V2
 */
public final class M3NavigationDrawer {

    private M3NavigationDrawer() {
    }

    /** Style principal Drawer M3 */
    public static void apply(NavigationView drawer, M3Colors c) {

        if (drawer == null || c == null) {
            return;
        }

        Context ctx = drawer.getContext();

        setShape(drawer, c.surfaceContainerLow);

        drawer.setItemIconTintList(M3Draw.checkedPair(
                c.onSecondaryContainer, c.onSurfaceVariant));

        drawer.setItemTextColor(M3Draw.checkedPair(
                c.onSecondaryContainer, c.onSurfaceVariant));

        // Élément sélectionné : pastille secondaryContainer
        StateListDrawable items = new StateListDrawable();

        items.addState(
                new int[]{android.R.attr.state_checked},
                M3Draw.solid(ctx, c.secondaryContainer, M3Draw.R_PILL));

        items.addState(
                new int[]{},
                new ColorDrawable(Color.TRANSPARENT));

        drawer.setItemBackground(items);
    }

    /** Forme M3 du Drawer (couleur de la palette courante) */
    public static void setShape(View drawer) {
        setShape(drawer, M3Engine.getColors().surfaceContainerLow);
    }

    /**
     * Forme M3 du Drawer : coins arrondis côté intérieur,
     * à droite pour un drawer à gauche, et inversement.
     * (L'ancienne version effaçait la couleur de fond.)
     */
    public static void setShape(View drawer, int color) {

        float r = M3Draw.dp(drawer.getContext(), M3Draw.R_DRAWER);

        boolean endDrawer = false;

        ViewGroup.LayoutParams lp = drawer.getLayoutParams();

        if (lp instanceof DrawerLayout.LayoutParams) {

            int abs = Gravity.getAbsoluteGravity(
                    ((DrawerLayout.LayoutParams) lp).gravity,
                    drawer.getLayoutDirection());

            endDrawer = (abs & Gravity.HORIZONTAL_GRAVITY_MASK)
                    == Gravity.RIGHT;
        }

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);

        shape.setCornerRadii(endDrawer
                ? new float[]{r, r, 0, 0, 0, 0, r, r}
                : new float[]{0, 0, r, r, r, r, 0, 0});

        drawer.setBackground(shape);
    }

    /** Élément sélectionné */
    public static void selectItem(View item, M3Colors c) {

        item.setBackground(M3Draw.solid(
                item.getContext(), c.primaryContainer, M3Draw.R_PILL));
    }
}
