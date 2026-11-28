package com.gostudio.m3.demo;

import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.gostudio.m3.ColorUtils;
import com.gostudio.m3.M3Colors;
import com.gostudio.m3.M3Engine;
import com.gostudio.m3.components.M3BottomSheet;
import com.gostudio.m3.components.M3ColorPicker;
import com.gostudio.m3.components.M3Dialog;
import com.gostudio.m3.components.M3Draw;
import com.gostudio.m3.components.M3Snackbar;

/**
 * M3 by GO Studio LLC - Exemple d'utilisation complet
 *
 * ============================================================
 *  RÉSUMÉ POUR UNE ACTIVITY EXISTANTE (Sketchware Pro)
 * ============================================================
 *
 *  1. Dans initializeLogic(), APRÈS setContentView :
 *
 *       M3Engine.applyToActivitiesIfAvailable(getApplication());
 *       M3Engine.apply(this);
 *
 *     La première ligne n'est nécessaire qu'une seule fois pour
 *     toute l'application (les autres Activity suivent d'elles-mêmes).
 *
 *  2. Colorer une vue : lui donner un tag (android:tag ou setTag) :
 *
 *       "m3:surfaceContainer"                 fond
 *       "m3:bg=primaryContainer;text=onPrimaryContainer"
 *       "m3:tint=primary"                     icône / case / progression
 *       "m3:outlined"  "m3:tonal"  "m3:filled" "m3:text" "m3:elevated"
 *       "m3:skip"                             ne pas toucher à cette vue
 *
 *  3. Composants à un seul style (switch, checkbox, radio, slider,
 *     progression, chip, FAB, barres de navigation, toolbar) :
 *     rien à faire, ils sont colorés d'office.
 *
 *  4. Vue créée plus tard (dialogue, fragment, ligne de liste) :
 *
 *       M3Engine.apply(maVue);
 *
 *  5. Lire les couleurs à la main :
 *
 *       M3Colors c = M3Engine.getColors();
 *       maVue.setBackgroundColor(c.surfaceContainer);
 *
 *  6. Réagir aux changements (fond d'écran, couleur, mode) :
 *
 *       M3Engine.addThemeListener(ecouteur);     // dans onCreate
 *       M3Engine.removeThemeListener(ecouteur);  // dans onDestroy
 *
 *  7. Changer la source des couleurs :
 *
 *       M3ColorPicker.show(this, M3Engine.getSeedColor(), null);
 *       M3Engine.setCustomColor(0xFF006A60, null);
 *       M3Engine.useWallpaperColors(true, null);
 *       M3Engine.setThemeMode(M3Engine.MODE_DARK, null);
 *
 *  PRÉREQUIS : le thème de l'Activity doit être un thème Material
 *  (Theme.Material3.DayNight.NoActionBar ou Theme.MaterialComponents.*),
 *  sinon MaterialSwitch, Chip, Slider... font planter l'écran.
 * ============================================================
 */
public class M3DemoActivity extends AppCompatActivity {

    private TextView seedLabel;
    private final View[] swatches = new View[6];

    // Appelé à chaque changement de palette (fond d'écran, couleur, mode)
    private final M3Engine.OnThemeReadyListener themeListener =
            new M3Engine.OnThemeReadyListener() {

        @Override
        public void onReady(M3Colors colors) {
            updatePreview();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Une seule fois pour toute l'application
        M3Engine.applyToActivitiesIfAvailable(getApplication());

        setContentView(buildUi());

        // 2. Applique la palette à cette Activity maintenant
        M3Engine.apply(this);

        // 3. Écoute les changements pour mettre à jour l'aperçu
        M3Engine.addThemeListener(themeListener);
        updatePreview();
    }

    @Override
    protected void onDestroy() {
        M3Engine.removeThemeListener(themeListener);
        super.onDestroy();
    }

    // Seulement si l'Activity déclare android:configChanges="uiMode"
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        M3Engine.onConfigurationChanged(this, null);
    }

    // --------------------------------------------------
    // INTERFACE
    // --------------------------------------------------

    private View buildUi() {

        int p = M3Draw.dp(this, 16);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(p, p, p, p);

        // Titre et seed courant
        TextView title = label("M3 by GO Studio LLC", 24, "onSurface");
        col.addView(title);

        seedLabel = label("", 14, "onSurfaceVariant");
        col.addView(seedLabel);

        // Aperçu de la palette lue à la main (couleurs du moteur)
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        for (int i = 0; i < swatches.length; i++) {

            View v = new View(this);
            v.setTag("m3:skip"); // colorée à la main dans updatePreview()
            swatches[i] = v;

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, M3Draw.dp(this, 36), 1f);
            lp.rightMargin = M3Draw.dp(this, 4);

            row.addView(v, lp);
        }

        col.addView(row, gap(12));

        // Carte avec contour
        MaterialCardView card = new MaterialCardView(this);
        card.setTag("m3:outlined");

        TextView inCard = label("Carte avec contour (m3:outlined)", 16, "onSurface");
        inCard.setPadding(p, p, p, p);
        card.addView(inCard);

        col.addView(card, gap(12));

        // Boutons : un style par tag
        col.addView(button("Bouton rempli", "filled"), gap(12));
        col.addView(button("Bouton tonal", "tonal"), gap(8));
        col.addView(button("Bouton avec contour", "outlined"), gap(8));
        col.addView(button("Bouton texte", "text"), gap(8));
        col.addView(button("Bouton élevé", "elevated"), gap(8));

        // Champs
        col.addView(field("Champ avec contour", "outlined"), gap(16));
        col.addView(field("Champ rempli", "filled"), gap(8));
        col.addView(field("Rechercher...", "search"), gap(8));

        // Champ Material (TextInputLayout) : style par tag
        TextInputLayout til = new TextInputLayout(this);
        til.setHint("Champ Material");
        til.setTag("m3:outlined");

        TextInputEditText tie = new TextInputEditText(til.getContext());
        til.addView(tie, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        col.addView(til, gap(8));

        // Composants automatiques : aucun tag nécessaire
        MaterialSwitch sw = new MaterialSwitch(this);
        sw.setText("Switch");
        sw.setChecked(true);
        col.addView(sw, gap(16));

        MaterialCheckBox cb = new MaterialCheckBox(this);
        cb.setText("Case à cocher");
        cb.setChecked(true);
        col.addView(cb, gap(4));

        MaterialRadioButton rb = new MaterialRadioButton(this);
        rb.setText("Bouton radio");
        rb.setChecked(true);
        col.addView(rb, gap(4));

        Slider slider = new Slider(this);
        slider.setValueFrom(0f);
        slider.setValueTo(100f);
        slider.setValue(40f);
        col.addView(slider, gap(8));

        LinearProgressIndicator progress = new LinearProgressIndicator(this);
        progress.setIndeterminate(true);
        col.addView(progress, gap(8));

        Chip chip = new Chip(this);
        chip.setText("Chip filtre");
        chip.setCheckable(true);
        chip.setChecked(true);
        col.addView(chip, gap(12));

        // Actions : changer la source des couleurs
        col.addView(action("Choisir une couleur", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                M3ColorPicker.show(
                        M3DemoActivity.this,
                        M3Engine.getSeedColor(),
                        null);
            }
        }), gap(20));

        col.addView(action("Couleurs du fond d'écran", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                M3Engine.useWallpaperColors(true, null);
            }
        }), gap(8));

        col.addView(action("Mode : système", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                M3Engine.setThemeMode(M3Engine.MODE_SYSTEM, null);
            }
        }), gap(8));

        col.addView(action("Mode : clair", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                M3Engine.setThemeMode(M3Engine.MODE_LIGHT, null);
            }
        }), gap(8));

        col.addView(action("Mode : sombre", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                M3Engine.setThemeMode(M3Engine.MODE_DARK, null);
            }
        }), gap(8));

        col.addView(action("Afficher une snackbar", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                M3Snackbar.show(v, "Message de la snackbar", "Annuler",
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                            }
                        });
            }
        }), gap(8));

        col.addView(action("Afficher une feuille du bas", new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                int pad = M3Draw.dp(M3DemoActivity.this, 24);

                TextView content = label(
                        "Contenu de la feuille du bas", 16, "onSurface");
                content.setPadding(pad, 0, pad, pad);

                M3BottomSheet.show(M3DemoActivity.this, content);
            }
        }), gap(8));

        col.addView(action("Afficher un dialogue", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog();
            }
        }), gap(8));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(col);

        return scroll;
    }

    private void showDialog() {

        new M3Dialog(this)
                .setTitle("Titre du dialogue")
                .setMessage("Ce dialogue suit la palette M3 courante.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("OK", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Toast.makeText(M3DemoActivity.this,
                                "OK", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    // --------------------------------------------------
    // MISE À JOUR (lecture manuelle des couleurs)
    // --------------------------------------------------

    private void updatePreview() {

        M3Colors c = M3Engine.getColors();

        seedLabel.setText("Seed : " + ColorUtils.toHex(M3Engine.getSeedColor())
                + (c.dark ? "  (sombre)" : "  (clair)")
                + "\nSource : " + M3Engine.getSeedSource()
                + "\nAndroid " + Build.VERSION.RELEASE
                + " (API " + Build.VERSION.SDK_INT + ")");

        int[] colors = {
                c.primary, c.primaryContainer,
                c.secondary, c.secondaryContainer,
                c.tertiary, c.tertiaryContainer
        };

        for (int i = 0; i < swatches.length; i++) {

            GradientDrawable d = new GradientDrawable();
            d.setColor(colors[i]);
            d.setCornerRadius(M3Draw.dp(this, 8));

            swatches[i].setBackground(d);
        }
    }

    // --------------------------------------------------
    // FABRIQUES DE VUES
    // --------------------------------------------------

    /** TextView dont la couleur suit un rôle M3 (tag "m3:text=..."). */
    private TextView label(String text, float sp, String role) {

        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sp);
        t.setTag("m3:text=" + role);

        return t;
    }

    /** MaterialButton dont le style est choisi par tag. */
    private MaterialButton button(String text, String style) {

        MaterialButton b = new MaterialButton(this);
        b.setText(text);
        b.setTag("m3:" + style);

        return b;
    }

    private EditText field(String hint, String style) {

        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTag("m3:" + style);

        return e;
    }

    private MaterialButton action(String text, View.OnClickListener l) {

        MaterialButton b = button(text, "tonal");
        b.setOnClickListener(l);

        return b;
    }

    private LinearLayout.LayoutParams gap(int topDp) {

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);

        lp.topMargin = M3Draw.dp(this, topDp);

        return lp;
    }
}
