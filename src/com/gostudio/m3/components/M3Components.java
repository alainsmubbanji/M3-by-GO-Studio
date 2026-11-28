package com.gostudio.m3.components;

import android.widget.Button;
import android.widget.EditText;

import androidx.cardview.widget.CardView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.loadingindicator.LoadingIndicator;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputLayout;
import com.gostudio.m3.M3Applier;
import com.gostudio.m3.components.navigation.M3NavigationDrawer;

/**
 * M3 by GO Studio LLC - M3Components
 *
 * AUTOMATIQUES (composants à un seul style) : colorés d'office,
 * sans tag, à chaque changement de palette.
 *   MaterialSwitch, MaterialCheckBox, MaterialRadioButton, Slider,
 *   Circular/LinearProgressIndicator, LoadingIndicator, Chip,
 *   FloatingActionButton, NavigationBarView, NavigationView, MaterialToolbar
 *
 * PAR TAG (composants à variantes) : android:tag="m3:<style>"
 *   Button / MaterialButton : filled, tonal, elevated, outlined, text
 *   CardView / MaterialCardView : filled, elevated, outlined
 *   EditText : filled, outlined, search, searchCompact
 *   TextInputLayout : filled, outlined
 *   Chip : selected, icon        FAB : secondary
 *   MaterialCheckBox / MaterialRadioButton / Slider : secondary
 *   NavigationBarView : primary  MaterialToolbar : elevated
 *   "m3:skip" exclut une vue.
 */
public final class M3Components {

    private static boolean defaultsRegistered = false;

    private M3Components() {
    }

    public static synchronized void registerDefaults() {

        if (defaultsRegistered) {
            return;
        }

        defaultsRegistered = true;

        // ---------------- Automatiques ----------------

        M3Applier.register(MaterialSwitch.class,
                (v, c) -> M3Switch.apply((MaterialSwitch) v, c));

        M3Applier.register(MaterialCheckBox.class,
                (v, c) -> M3Checkbox.apply((MaterialCheckBox) v, c));

        M3Applier.register(MaterialRadioButton.class,
                (v, c) -> M3RadioButton.apply((MaterialRadioButton) v, c));

        M3Applier.register(Slider.class,
                (v, c) -> M3Slider.apply((Slider) v, c));

        M3Applier.register(CircularProgressIndicator.class,
                (v, c) -> M3ProgressIndicator.circular(
                        (CircularProgressIndicator) v, c));

        M3Applier.register(LinearProgressIndicator.class,
                (v, c) -> M3ProgressIndicator.linear(
                        (LinearProgressIndicator) v, c));

        M3Applier.register(LoadingIndicator.class,
                (v, c) -> M3ProgressIndicator.circularloading(
                        (LoadingIndicator) v, c));

        M3Applier.register(Chip.class,
                (v, c) -> M3Chip.apply((Chip) v, c));

        M3Applier.register(FloatingActionButton.class,
                (v, c) -> M3FAB.apply((FloatingActionButton) v, c));

        M3Applier.register(NavigationBarView.class,
                (v, c) -> M3Navigation.apply((NavigationBarView) v, c));

        M3Applier.register(NavigationView.class,
                (v, c) -> M3NavigationDrawer.apply((NavigationView) v, c));

        M3Applier.register(MaterialToolbar.class,
                (v, c) -> M3TopBar.apply((MaterialToolbar) v, c));

        // ---------------- Par tag : boutons ----------------

        M3Applier.registerStyle("filled", Button.class,
                (v, c) -> M3Button.filled((Button) v, c));
        M3Applier.registerStyle("tonal", Button.class,
                (v, c) -> M3Button.tonal((Button) v, c));
        M3Applier.registerStyle("elevated", Button.class,
                (v, c) -> M3Button.elevated((Button) v, c));
        M3Applier.registerStyle("outlined", Button.class,
                (v, c) -> M3Button.outlined((Button) v, c));
        M3Applier.registerStyle("text", Button.class,
                (v, c) -> M3Button.text((Button) v, c));

        // ---------------- Par tag : cartes ----------------

        M3Applier.registerStyle("filled", CardView.class,
                (v, c) -> M3Card.apply((CardView) v, c));
        M3Applier.registerStyle("elevated", CardView.class,
                (v, c) -> M3Card.setElevated((CardView) v, c));
        M3Applier.registerStyle("outlined", CardView.class,
                (v, c) -> M3Card.setOutlined((CardView) v, c));

        // ---------------- Par tag : champs ----------------

        M3Applier.registerStyle("filled", EditText.class,
                (v, c) -> M3TextField.filled((EditText) v, c));
        M3Applier.registerStyle("outlined", EditText.class,
                (v, c) -> M3TextField.outlined((EditText) v, c));
        M3Applier.registerStyle("filled", TextInputLayout.class,
                (v, c) -> M3TextInput.filled((TextInputLayout) v, c));
        M3Applier.registerStyle("outlined", TextInputLayout.class,
                (v, c) -> M3TextInput.outlined((TextInputLayout) v, c));
        M3Applier.registerStyle("search", EditText.class,
                (v, c) -> M3SearchBar.apply((EditText) v, c));
        M3Applier.registerStyle("searchCompact", EditText.class,
                (v, c) -> M3SearchBar.compact((EditText) v, c));

        // ---------------- Par tag : variantes ----------------

        M3Applier.registerStyle("selected", Chip.class,
                (v, c) -> M3Chip.selected((Chip) v, c));
        M3Applier.registerStyle("icon", Chip.class,
                (v, c) -> M3Chip.withIcon((Chip) v, c));

        M3Applier.registerStyle("secondary", FloatingActionButton.class,
                (v, c) -> M3FAB.secondary((FloatingActionButton) v, c));
        M3Applier.registerStyle("secondary", MaterialCheckBox.class,
                (v, c) -> M3Checkbox.secondary((MaterialCheckBox) v, c));
        M3Applier.registerStyle("secondary", MaterialRadioButton.class,
                (v, c) -> M3RadioButton.secondary((MaterialRadioButton) v, c));
        M3Applier.registerStyle("secondary", Slider.class,
                (v, c) -> M3Slider.secondary((Slider) v, c));

        M3Applier.registerStyle("primary", NavigationBarView.class,
                (v, c) -> M3Navigation.primary((NavigationBarView) v, c));

        M3Applier.registerStyle("elevated", MaterialToolbar.class,
                (v, c) -> M3TopBar.elevated((MaterialToolbar) v, null, c));
    }
}
