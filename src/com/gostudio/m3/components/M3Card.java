package com.gostudio.m3.components;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;

import androidx.cardview.widget.CardView;

import com.google.android.material.card.MaterialCardView;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3Card V2
 * Fonctionne avec CardView et MaterialCardView.
 */
public final class M3Card {

    private M3Card() {
    }

    /** Carte M3 par défaut */
    public static void apply(CardView card, M3Colors colors) {
        style(card, colors, colors.surfaceContainer, 0f, false);
    }

    /** Carte élevée */
    public static void setElevated(CardView card, M3Colors colors) {
        style(card, colors, colors.surface, 4f, false);
    }

    /** Carte avec contour */
    public static void setOutlined(CardView card, M3Colors colors) {
        style(card, colors, colors.surface, 0f, true);
    }

    private static void style(
            CardView card,
            M3Colors c,
            int fill,
            float elevationDp,
            boolean outlined) {

        if (card == null || c == null) {
            return;
        }

        Context ctx = card.getContext();

        card.setCardBackgroundColor(fill);
        card.setRadius(M3Draw.dp(ctx, M3Draw.R_CARD));
        card.setCardElevation(M3Draw.dp(ctx, elevationDp));

        if (card instanceof MaterialCardView) {

            MaterialCardView m = (MaterialCardView) card;
            m.setStrokeColor(outlined ? c.outlineVariant : Color.TRANSPARENT);
            m.setStrokeWidth(outlined ? M3Draw.dp(ctx, 1) : 0);
            return;
        }

        // CardView simple : le contour est dessiné en premier plan
        if (Build.VERSION.SDK_INT >= 23) {

            if (outlined) {

                GradientDrawable stroke = new GradientDrawable();
                stroke.setColor(Color.TRANSPARENT);
                stroke.setCornerRadius(M3Draw.dp(ctx, M3Draw.R_CARD));
                stroke.setStroke(M3Draw.dp(ctx, 1), c.outlineVariant);

                card.setForeground(stroke);

            } else {

                card.setForeground(null);
            }
        }
    }
}
