package com.gostudio.m3.components;

import android.content.res.ColorStateList;
import android.graphics.Color;

import com.google.android.material.chip.Chip;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3Chip V2
 * Non coché : contour ; coché : conteneur secondaire.
 */
public final class M3Chip {

    private M3Chip() {
    }

    private static final int[][] STATES = new int[][]{
            new int[]{-android.R.attr.state_enabled},
            new int[]{android.R.attr.state_checked},
            new int[]{}
    };

    /** Chip filtre M3 */
    public static void apply(Chip chip, M3Colors c) {

        if (chip == null || c == null) {
            return;
        }

        chip.setChipBackgroundColor(new ColorStateList(STATES, new int[]{
                M3Draw.container12(c),
                c.secondaryContainer,
                c.surfaceContainerLow}));

        chip.setTextColor(new ColorStateList(STATES, new int[]{
                M3Draw.content38(c),
                c.onSecondaryContainer,
                c.onSurfaceVariant}));

        chip.setChipStrokeColor(new ColorStateList(STATES, new int[]{
                M3Draw.container12(c),
                Color.TRANSPARENT,
                c.outlineVariant}));

        chip.setChipStrokeWidth(M3Draw.dp(chip.getContext(), 1));
        chip.setChipCornerRadius(M3Draw.dp(chip.getContext(), M3Draw.R_CHIP));
        chip.setElevation(0f);
    }

    /** Chip sélectionné (toujours en couleur principale) */
    public static void selected(Chip chip, M3Colors c) {

        if (chip == null || c == null) {
            return;
        }

        chip.setChipBackgroundColor(ColorStateList.valueOf(c.primary));
        chip.setTextColor(c.onPrimary);
    }

    /** Chip avec icône */
    public static void withIcon(Chip chip, M3Colors c) {

        if (chip == null || c == null) {
            return;
        }

        apply(chip, c);

        ColorStateList icon = M3Draw.checkedPair(
                c.onSecondaryContainer, c.onSurfaceVariant);

        chip.setChipIconTint(icon);
        chip.setCheckedIconTint(icon);
    }
}
