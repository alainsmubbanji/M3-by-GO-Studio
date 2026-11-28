package com.gostudio.m3;

import android.graphics.Color;

/**
 * M3 by GO Studio LLC
 * M3Colors V3
 *
 * Contient les rôles de couleurs de l'interface.
 * Les noms de V2 sont conservés.
 */
public class M3Colors {

    // Mode de la palette (rempli par PaletteGenerator)
    public boolean dark;

    // Principales
    public int primary;
    public int onPrimary;
    public int primaryContainer;
    public int onPrimaryContainer;

    // Secondaires
    public int secondary;
    public int onSecondary;
    public int secondaryContainer;
    public int onSecondaryContainer;

    // Tertiaires
    public int tertiary;
    public int onTertiary;
    public int tertiaryContainer;
    public int onTertiaryContainer;

    // Accent
    public int accent;

    // Fond et surfaces
    public int background;
    public int onBackground;

    public int surface;
    public int onSurface;
    public int surfaceTint;

    public int surfaceVariant;
    public int onSurfaceVariant;

    public int surfaceDim;
    public int surfaceBright;
    public int surfaceContainerLowest;
    public int surfaceContainerLow;
    public int surfaceContainer;
    public int surfaceContainerHigh;
    public int surfaceContainerHighest;

    public int inverseSurface;
    public int inverseOnSurface;
    public int inversePrimary;

    // Contours
    public int outline;
    public int outlineVariant;

    // États
    public int error;
    public int onError;
    public int errorContainer;
    public int onErrorContainer;

    public int success;
    public int onSuccess;
    public int successContainer;
    public int onSuccessContainer;

    public int warning;
    public int onWarning;
    public int warningContainer;
    public int onWarningContainer;

    public int info;
    public int onInfo;
    public int infoContainer;
    public int onInfoContainer;

    // Autres
    public int disabled;
    public int onDisabled;

    public int scrim;
    public int shadow;

    public M3Colors() {
        setLightDefaults();
    }

    /** Palette claire par défaut. */
    public void setLightDefaults() {

        dark = false;

        primary = 0xFF6750A4;
        onPrimary = Color.WHITE;
        primaryContainer = 0xFFEADDFF;
        onPrimaryContainer = 0xFF21005D;

        secondary = 0xFF625B71;
        onSecondary = Color.WHITE;
        secondaryContainer = 0xFFE8DEF8;
        onSecondaryContainer = 0xFF1D192B;

        tertiary = 0xFF7D5260;
        onTertiary = Color.WHITE;
        tertiaryContainer = 0xFFFFD8E4;
        onTertiaryContainer = 0xFF31111D;

        accent = primary;

        background = 0xFFFEF7FF;
        onBackground = 0xFF1D1B20;

        surface = 0xFFFEF7FF;
        onSurface = 0xFF1D1B20;
        surfaceTint = primary;

        surfaceVariant = 0xFFE7E0EC;
        onSurfaceVariant = 0xFF49454F;

        surfaceDim = 0xFFDED8E1;
        surfaceBright = 0xFFFEF7FF;
        surfaceContainerLowest = 0xFFFFFFFF;
        surfaceContainerLow = 0xFFF7F2FA;
        surfaceContainer = 0xFFF3EDF7;
        surfaceContainerHigh = 0xFFECE6F0;
        surfaceContainerHighest = 0xFFE6E0E9;

        inverseSurface = 0xFF322F35;
        inverseOnSurface = 0xFFF5EFF7;
        inversePrimary = 0xFFD0BCFF;

        outline = 0xFF79747E;
        outlineVariant = 0xFFCAC4D0;

        error = 0xFFB3261E;
        onError = Color.WHITE;
        errorContainer = 0xFFF9DEDC;
        onErrorContainer = 0xFF410E0B;

        success = 0xFF386A20;
        onSuccess = Color.WHITE;
        successContainer = 0xFFC7F0AC;
        onSuccessContainer = 0xFF102000;

        warning = 0xFF8C5000;
        onWarning = Color.WHITE;
        warningContainer = 0xFFFFDDB3;
        onWarningContainer = 0xFF2D1600;

        info = 0xFF0061A4;
        onInfo = Color.WHITE;
        infoContainer = 0xFFD1E4FF;
        onInfoContainer = 0xFF001D36;

        disabled = 0xFF79747E;
        onDisabled = 0xFFE6E0E9;

        scrim = 0x66000000;
        shadow = Color.BLACK;
    }

    /** Palette sombre par défaut. */
    public void setDarkDefaults() {

        dark = true;

        primary = 0xFFD0BCFF;
        onPrimary = 0xFF381E72;
        primaryContainer = 0xFF4F378B;
        onPrimaryContainer = 0xFFEADDFF;

        secondary = 0xFFCCC2DC;
        onSecondary = 0xFF332D41;
        secondaryContainer = 0xFF4A4458;
        onSecondaryContainer = 0xFFE8DEF8;

        tertiary = 0xFFEFB8C8;
        onTertiary = 0xFF492532;
        tertiaryContainer = 0xFF633B48;
        onTertiaryContainer = 0xFFFFD8E4;

        accent = primary;

        background = 0xFF141218;
        onBackground = 0xFFE6E0E9;

        surface = 0xFF141218;
        onSurface = 0xFFE6E0E9;
        surfaceTint = primary;

        surfaceVariant = 0xFF49454F;
        onSurfaceVariant = 0xFFCAC4D0;

        surfaceDim = 0xFF141218;
        surfaceBright = 0xFF3B383E;
        surfaceContainerLowest = 0xFF0F0D13;
        surfaceContainerLow = 0xFF1D1B20;
        surfaceContainer = 0xFF211F26;
        surfaceContainerHigh = 0xFF2B2930;
        surfaceContainerHighest = 0xFF36343B;

        inverseSurface = 0xFFE6E0E9;
        inverseOnSurface = 0xFF322F35;
        inversePrimary = 0xFF6750A4;

        outline = 0xFF938F99;
        outlineVariant = 0xFF49454F;

        error = 0xFFF2B8B5;
        onError = 0xFF601410;
        errorContainer = 0xFF8C1D18;
        onErrorContainer = 0xFFF9DEDC;

        success = 0xFF9ED67D;
        onSuccess = 0xFF193800;
        successContainer = 0xFF285018;
        onSuccessContainer = 0xFFC7F0AC;

        warning = 0xFFFFB95C;
        onWarning = 0xFF482900;
        warningContainer = 0xFF693C00;
        onWarningContainer = 0xFFFFDDB3;

        info = 0xFF9ECAFF;
        onInfo = 0xFF003258;
        infoContainer = 0xFF00497A;
        onInfoContainer = 0xFFD1E4FF;

        disabled = 0xFF938F99;
        onDisabled = 0xFF49454F;

        scrim = 0x99000000;
        shadow = Color.BLACK;
    }

    /** Copie les couleurs d'une autre instance. */
    public void copyFrom(M3Colors source) {

        if (source == null) {
            return;
        }

        dark = source.dark;

        primary = source.primary;
        onPrimary = source.onPrimary;
        primaryContainer = source.primaryContainer;
        onPrimaryContainer = source.onPrimaryContainer;

        secondary = source.secondary;
        onSecondary = source.onSecondary;
        secondaryContainer = source.secondaryContainer;
        onSecondaryContainer = source.onSecondaryContainer;

        tertiary = source.tertiary;
        onTertiary = source.onTertiary;
        tertiaryContainer = source.tertiaryContainer;
        onTertiaryContainer = source.onTertiaryContainer;

        accent = source.accent;

        background = source.background;
        onBackground = source.onBackground;

        surface = source.surface;
        onSurface = source.onSurface;
        surfaceTint = source.surfaceTint;

        surfaceVariant = source.surfaceVariant;
        onSurfaceVariant = source.onSurfaceVariant;

        surfaceDim = source.surfaceDim;
        surfaceBright = source.surfaceBright;
        surfaceContainerLowest = source.surfaceContainerLowest;
        surfaceContainerLow = source.surfaceContainerLow;
        surfaceContainer = source.surfaceContainer;
        surfaceContainerHigh = source.surfaceContainerHigh;
        surfaceContainerHighest = source.surfaceContainerHighest;

        inverseSurface = source.inverseSurface;
        inverseOnSurface = source.inverseOnSurface;
        inversePrimary = source.inversePrimary;

        outline = source.outline;
        outlineVariant = source.outlineVariant;

        error = source.error;
        onError = source.onError;
        errorContainer = source.errorContainer;
        onErrorContainer = source.onErrorContainer;

        success = source.success;
        onSuccess = source.onSuccess;
        successContainer = source.successContainer;
        onSuccessContainer = source.onSuccessContainer;

        warning = source.warning;
        onWarning = source.onWarning;
        warningContainer = source.warningContainer;
        onWarningContainer = source.onWarningContainer;

        info = source.info;
        onInfo = source.onInfo;
        infoContainer = source.infoContainer;
        onInfoContainer = source.onInfoContainer;

        disabled = source.disabled;
        onDisabled = source.onDisabled;

        scrim = source.scrim;
        shadow = source.shadow;
    }
}
