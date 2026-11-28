package com.gostudio.m3.components;

import com.google.android.material.radiobutton.MaterialRadioButton;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3RadioButton V2 (états désactivé / coché / normal)
 */
public final class M3RadioButton {

    private M3RadioButton() {
    }

    /** RadioButton principal M3 */
    public static void apply(MaterialRadioButton radio, M3Colors colors) {
        style(radio, colors, colors.primary);
    }

    /** RadioButton secondaire */
    public static void secondary(MaterialRadioButton radio, M3Colors colors) {
        style(radio, colors, colors.secondary);
    }

    private static void style(MaterialRadioButton r, M3Colors c, int accent) {

        if (r == null || c == null) {
            return;
        }

        r.setButtonTintList(M3Draw.checkable(
                M3Draw.content38(c), accent, c.onSurfaceVariant));

        r.setTextColor(M3Draw.states(c.onSurface, M3Draw.content38(c)));
    }
}
