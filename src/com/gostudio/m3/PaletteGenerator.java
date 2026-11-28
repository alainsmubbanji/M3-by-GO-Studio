package com.gostudio.m3;

/**
 * M3 by GO Studio LLC - PaletteGenerator V2
 * Génère les rôles M3 à partir d'un seed, sans dépendre de Material.
 */
public class PaletteGenerator {

    private final int seedColor;

    public PaletteGenerator(int seedColor) {
        this.seedColor = seedColor;
    }

    /** Compatibilité avec l'ancien code : palette claire. */
    public M3Colors generate() {
        return generate(false);
    }

    public M3Colors generate(boolean dark) {

        M3Colors c = new M3Colors();
        c.dark = dark;

        float[] s = GoTonal.fromColor(seedColor);
        float h = s[0];

        // {teinte, chroma} de chaque palette tonale (valeurs M3)
        float[] P = {h, Math.max(48f, s[1])};
        float[] S = {h, 16f};
        float[] T = {(h + 60f) % 360f, 24f};
        float[] N = {h, 4f};
        float[] NV = {h, 8f};
        float[] E = {25f, 84f};

        // Primary
        c.primary = tn(P, dark, 40, 80);
        c.onPrimary = tn(P, dark, 100, 20);
        c.primaryContainer = tn(P, dark, 90, 30);
        c.onPrimaryContainer = tn(P, dark, 10, 90);

        // Secondary
        c.secondary = tn(S, dark, 40, 80);
        c.onSecondary = tn(S, dark, 100, 20);
        c.secondaryContainer = tn(S, dark, 90, 30);
        c.onSecondaryContainer = tn(S, dark, 10, 90);

        // Tertiary
        c.tertiary = tn(T, dark, 40, 80);
        c.onTertiary = tn(T, dark, 100, 20);
        c.tertiaryContainer = tn(T, dark, 90, 30);
        c.onTertiaryContainer = tn(T, dark, 10, 90);

        // Error
        c.error = tn(E, dark, 40, 80);
        c.onError = tn(E, dark, 100, 20);
        c.errorContainer = tn(E, dark, 90, 30);
        c.onErrorContainer = tn(E, dark, 10, 90);

        // Background et surfaces
        c.background = tn(N, dark, 98, 6);
        c.onBackground = tn(N, dark, 10, 90);
        c.surface = c.background;
        c.onSurface = c.onBackground;
        c.surfaceVariant = tn(NV, dark, 90, 30);
        c.onSurfaceVariant = tn(NV, dark, 30, 80);
        c.surfaceTint = c.primary;

        c.surfaceDim = tn(N, dark, 87, 6);
        c.surfaceBright = tn(N, dark, 98, 24);
        c.surfaceContainerLowest = tn(N, dark, 100, 4);
        c.surfaceContainerLow = tn(N, dark, 96, 10);
        c.surfaceContainer = tn(N, dark, 94, 12);
        c.surfaceContainerHigh = tn(N, dark, 92, 17);
        c.surfaceContainerHighest = tn(N, dark, 90, 22);

        c.inverseSurface = tn(N, dark, 20, 90);
        c.inverseOnSurface = tn(N, dark, 95, 20);
        c.inversePrimary = tn(P, dark, 80, 40);

        // Contours
        c.outline = tn(NV, dark, 50, 60);
        c.outlineVariant = tn(NV, dark, 80, 30);

        c.scrim = dark ? 0x99000000 : 0x66000000;

        // Couleurs sémantiques : valeurs par défaut, harmonisées avec primary
        M3Colors d = new M3Colors();
        if (dark) {
            d.setDarkDefaults();
        }

        c.success = GoTonal.harmonize(d.success, c.primary);
        c.successContainer = GoTonal.harmonize(d.successContainer, c.primary);
        c.warning = GoTonal.harmonize(d.warning, c.primary);
        c.warningContainer = GoTonal.harmonize(d.warningContainer, c.primary);
        c.info = GoTonal.harmonize(d.info, c.primary);
        c.infoContainer = GoTonal.harmonize(d.infoContainer, c.primary);

        c.onSuccess = d.onSuccess;
        c.onSuccessContainer = d.onSuccessContainer;
        c.onWarning = d.onWarning;
        c.onWarningContainer = d.onWarningContainer;
        c.onInfo = d.onInfo;
        c.onInfoContainer = d.onInfoContainer;

        c.disabled = d.disabled;
        c.onDisabled = d.onDisabled;
        c.shadow = d.shadow;

        c.accent = c.primary;

        return c;
    }

    private static int tn(float[] p, boolean dark, int light, int night) {
        return GoTonal.color(p[0], p[1], dark ? night : light);
    }
}
