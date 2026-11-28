package com.gostudio.m3.components;

import android.content.res.ColorStateList;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3Checkbox V2 (états désactivé / coché / normal)
 */
public final class M3Checkbox {

    private M3Checkbox() {
    }

    /** Checkbox principale M3 */
    public static void apply(MaterialCheckBox checkBox, M3Colors colors) {
        style(checkBox, colors, colors.primary);
    }

    /** Checkbox secondaire */
    public static void secondary(MaterialCheckBox checkBox, M3Colors colors) {
        style(checkBox, colors, colors.secondary);
    }

    private static void style(MaterialCheckBox cb, M3Colors c, int accent) {

        if (cb == null || c == null) {
            return;
        }

        cb.setButtonTintList(M3Draw.checkable(
                M3Draw.content38(c), accent, c.onSurfaceVariant));

        // Coche à l'intérieur de la case (retirez si votre Material est ancien)
        cb.setButtonIconTintList(ColorStateList.valueOf(c.onPrimary));

        cb.setTextColor(M3Draw.states(c.onSurface, M3Draw.content38(c)));
    }
}
