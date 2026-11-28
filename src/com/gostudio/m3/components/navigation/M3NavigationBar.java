package com.gostudio.m3.components.navigation;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.gostudio.m3.M3Colors;
import com.gostudio.m3.components.M3Navigation;

/**
 * M3 by GO Studio LLC - M3NavigationBar V2
 * Délègue à M3Navigation (même rendu, une seule logique).
 */
public final class M3NavigationBar {

    private M3NavigationBar() {
    }

    /** Navigation Bar M3 */
    public static void apply(BottomNavigationView bar, M3Colors colors) {
        M3Navigation.apply(bar, colors);
    }

    /** Couleur active principale */
    public static void selected(BottomNavigationView bar, M3Colors colors) {
        M3Navigation.primary(bar, colors);
    }
}
