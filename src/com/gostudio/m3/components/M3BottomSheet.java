package com.gostudio.m3.components;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;
import com.gostudio.m3.M3Engine;

/**
 * M3 by GO Studio LLC - M3BottomSheet
 *
 * Feuille du bas Material 3 : fond surfaceContainerLow, poignée,
 * et couleurs appliquées aux vues taguées "m3:" qu'elle contient.
 * Les coins arrondis viennent du thème Material de l'Activity.
 */
public final class M3BottomSheet {

    private M3BottomSheet() {
    }

    /** Crée la feuille sans l'afficher. */
    public static BottomSheetDialog create(Context context, View content) {

        M3Colors c = M3Engine.getColors();

        BottomSheetDialog dialog = new BottomSheetDialog(context);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);

        // Poignée
        View handle = new View(context);
        handle.setBackground(M3Draw.solid(
                context,
                ColorUtils.withAlpha(c.onSurfaceVariant, 102),
                2f));

        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(
                M3Draw.dp(context, 32),
                M3Draw.dp(context, 4));

        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.topMargin = M3Draw.dp(context, 12);
        handleParams.bottomMargin = M3Draw.dp(context, 12);

        root.addView(handle, handleParams);

        // Contenu
        if (content != null) {

            if (content.getParent() instanceof ViewGroup) {
                ((ViewGroup) content.getParent()).removeView(content);
            }

            root.addView(content, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Vues taguées à l'intérieur de la feuille
        M3Engine.apply(root);

        dialog.setContentView(root);

        // Fond de la feuille : teinte surfaceContainerLow
        ViewParent sheet = root.getParent();

        if (sheet instanceof View) {
            ((View) sheet).setBackgroundTintList(
                    ColorStateList.valueOf(c.surfaceContainerLow));
        }

        return dialog;
    }

    /** Crée et affiche la feuille. */
    public static BottomSheetDialog show(Context context, View content) {

        BottomSheetDialog dialog = create(context, content);
        dialog.show();

        return dialog;
    }
}
