package com.gostudio.m3.components;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;

import com.google.android.material.button.MaterialButton;
import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3Button V2
 * Fonctionne avec Button et MaterialButton.
 */
public final class M3Button {

    private static final int FILLED = 0;
    private static final int TONAL = 1;
    private static final int ELEVATED = 2;
    private static final int OUTLINED = 3;
    private static final int TEXT = 4;

    private M3Button() {
    }

    /** Bouton principal M3 */
    public static void filled(Button button, M3Colors colors) {
        style(button, colors, FILLED);
    }

    /** Bouton tonal */
    public static void tonal(Button button, M3Colors colors) {
        style(button, colors, TONAL);
    }

    /** Bouton avec contour */
    public static void outlined(Button button, M3Colors colors) {
        style(button, colors, OUTLINED);
    }

    /** Bouton texte simple */
    public static void text(Button button, M3Colors colors) {
        style(button, colors, TEXT);
    }

    /** Bouton élevé */
    public static void elevated(Button button, M3Colors colors) {
        style(button, colors, ELEVATED);
    }

    private static void style(Button b, M3Colors c, int kind) {

        if (b == null || c == null) {
            return;
        }

        Context ctx = b.getContext();

        int fill = Color.TRANSPARENT;
        int text = c.primary;
        boolean outlined = false;
        boolean elevated = false;

        switch (kind) {
            case FILLED:
                fill = c.primary;
                text = c.onPrimary;
                break;
            case TONAL:
                fill = c.secondaryContainer;
                text = c.onSecondaryContainer;
                break;
            case ELEVATED:
                fill = c.surfaceContainer;
                elevated = true;
                break;
            case OUTLINED:
                outlined = true;
                break;
            default:
                break;
        }

        boolean hasFill = fill != Color.TRANSPARENT;

        ColorStateList textList =
                M3Draw.states(text, M3Draw.content38(c));

        ColorStateList fillList = M3Draw.states(
                fill,
                hasFill ? M3Draw.container12(c) : Color.TRANSPARENT);

        ColorStateList strokeList = outlined
                ? M3Draw.states(c.outline, M3Draw.container12(c))
                : null;

        b.setTextColor(textList);
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        b.setElevation(elevated ? M3Draw.dp(ctx, 1) : 0f);

        if (b instanceof MaterialButton) {

            MaterialButton m = (MaterialButton) b;

            m.setBackgroundTintList(fillList);
            m.setStrokeColor(strokeList != null
                    ? strokeList
                    : ColorStateList.valueOf(Color.TRANSPARENT));
            m.setStrokeWidth(outlined ? M3Draw.dp(ctx, 1) : 0);
            m.setRippleColor(ColorStateList.valueOf(
                    ColorUtils.withAlpha(text, M3Draw.ALPHA_PRESSED)));
            m.setIconTint(textList);
            return;
        }

        GradientDrawable content = M3Draw.shape(
                ctx, fillList, M3Draw.R_PILL, strokeList, 1f);

        b.setBackground(
                M3Draw.ripple(ctx, text, content, M3Draw.R_PILL));

        int padH = M3Draw.dp(ctx, kind == TEXT ? 12 : 24);
        int padV = M3Draw.dp(ctx, 10);

        b.setPadding(padH, padV, padH, padV);
        b.setMinHeight(M3Draw.dp(ctx, 40));
        b.setMinimumHeight(M3Draw.dp(ctx, 40));
    }
}
