package com.gostudio.m3.components;

import android.content.res.ColorStateList;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;

/**
 * M3 by GO Studio LLC - M3Switch V2
 *
 * Couleurs du MaterialSwitch selon la spécification Material 3,
 * y compris l'état désactivé.
 */
public final class M3Switch {

    // 38 % et 12 % d'opacité (états désactivés M3)
    private static final int ALPHA_38 = 97;
    private static final int ALPHA_12 = 31;

    private M3Switch() {
    }

    /**
     * Switch principal M3
     */
    public static void apply(
            MaterialSwitch switchView,
            M3Colors colors) {

        if (switchView == null || colors == null) {
            return;
        }

        // L'ordre compte : le premier état qui correspond est utilisé
        int[][] states = new int[][] {

                new int[] {
                        -android.R.attr.state_enabled,
                        android.R.attr.state_checked
                },

                new int[] {
                        -android.R.attr.state_enabled
                },

                new int[] {
                        android.R.attr.state_checked
                },

                new int[] {}
        };

        int[] thumbColors = new int[] {
                colors.surface,
                ColorUtils.withAlpha(colors.onSurface, ALPHA_38),
                colors.onPrimary,
                colors.outline
        };

        int[] trackColors = new int[] {
                ColorUtils.withAlpha(colors.onSurface, ALPHA_12),
                ColorUtils.withAlpha(
                        colors.surfaceContainerHighest, ALPHA_12),
                colors.primary,
                colors.surfaceContainerHighest
        };

        // Contour de la piste (visible uniquement à l'état désactivé/éteint)
        int[] decorationColors = new int[] {
                0x00000000,
                ColorUtils.withAlpha(colors.onSurface, ALPHA_12),
                0x00000000,
                colors.outline
        };

        // Icône dans le curseur
        int[] iconColors = new int[] {
                ColorUtils.withAlpha(colors.onSurface, ALPHA_38),
                ColorUtils.withAlpha(
                        colors.surfaceContainerHighest, ALPHA_38),
                colors.onPrimaryContainer,
                colors.surfaceContainerHighest
        };

        switchView.setThumbTintList(
                new ColorStateList(states, thumbColors));

        switchView.setTrackTintList(
                new ColorStateList(states, trackColors));

        switchView.setTrackDecorationTintList(
                new ColorStateList(states, decorationColors));

        switchView.setThumbIconTintList(
                new ColorStateList(states, iconColors));
    }

    /**
     * Switch avec animation
     */
    public static void animate(
            final MaterialSwitch switchView) {

        switchView.animate()
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(100)
                .withEndAction(new Runnable() {

                    @Override
                    public void run() {

                        switchView.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(100)
                                .start();
                    }
                })
                .start();
    }
}
