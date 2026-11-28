package com.gostudio.m3.components;

import android.content.res.ColorStateList;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputLayout;
import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3TextInput
 *
 * Champ de texte Material (TextInputLayout) : libellé flottant, message
 * d'erreur, aide, compteur et icônes suivent la palette.
 *
 * Styles par tag : "m3:filled" et "m3:outlined".
 */
public final class M3TextInput {

    private M3TextInput() {
    }

    /** Champ rempli */
    public static void filled(TextInputLayout layout, M3Colors c) {
        style(layout, c, true);
    }

    /** Champ avec contour */
    public static void outlined(TextInputLayout layout, M3Colors c) {
        style(layout, c, false);
    }

    private static void style(TextInputLayout t, M3Colors c, boolean filled) {

        if (t == null || c == null) {
            return;
        }

        float radius = M3Draw.dp(t.getContext(), M3Draw.R_FIELD);

        t.setBoxBackgroundMode(filled
                ? TextInputLayout.BOX_BACKGROUND_FILLED
                : TextInputLayout.BOX_BACKGROUND_OUTLINE);

        t.setBoxCornerRadii(radius, radius, radius, radius);

        if (filled) {
            t.setBoxBackgroundColor(c.surfaceContainerHighest);
        }

        // Contour (en mode rempli : trait du bas) : désactivé, focus, normal
        t.setBoxStrokeColorStateList(focusStates(
                M3Draw.container12(c),
                c.primary,
                filled ? c.onSurfaceVariant : c.outline));

        t.setBoxStrokeErrorColor(ColorStateList.valueOf(c.error));

        // Libellé : normal, puis flottant quand le champ a le focus
        t.setDefaultHintTextColor(focusStates(
                M3Draw.content38(c),
                c.onSurfaceVariant,
                c.onSurfaceVariant));

        t.setHintTextColor(ColorStateList.valueOf(c.primary));

        t.setErrorTextColor(ColorStateList.valueOf(c.error));
        t.setHelperTextColor(ColorStateList.valueOf(c.onSurfaceVariant));
        t.setCounterTextColor(ColorStateList.valueOf(c.onSurfaceVariant));
        t.setCounterOverflowTextColor(ColorStateList.valueOf(c.error));

        t.setStartIconTintList(ColorStateList.valueOf(c.onSurfaceVariant));
        t.setEndIconTintList(ColorStateList.valueOf(c.onSurfaceVariant));
        t.setErrorIconTintList(ColorStateList.valueOf(c.error));

        EditText edit = t.getEditText();

        if (edit != null) {
            edit.setTextColor(M3Draw.states(c.onSurface, M3Draw.content38(c)));
            edit.setHighlightColor(ColorUtils.withAlpha(c.primary, 77));
        }
    }

    /** Liste de couleurs : désactivé, focus, normal. */
    private static ColorStateList focusStates(
            int disabled,
            int focused,
            int normal) {

        return new ColorStateList(
                new int[][]{
                        new int[]{-android.R.attr.state_enabled},
                        new int[]{android.R.attr.state_focused},
                        new int[]{}
                },
                new int[]{disabled, focused, normal});
    }
}
