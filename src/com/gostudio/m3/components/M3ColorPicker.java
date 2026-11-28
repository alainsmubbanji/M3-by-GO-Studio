package com.gostudio.m3.components;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.gostudio.m3.M3ColorPickerStorage;
import com.gostudio.m3.M3Colors;
import com.gostudio.m3.M3Engine;

/**
 * M3 by GO Studio LLC - M3ColorPicker V2
 *
 * Suit maintenant la palette du moteur (clair / sombre), aperçu en direct
 * pendant la saisie du HEX, et applique la couleur via M3Engine.
 */
public final class M3ColorPicker {

    private static final int[] COLORS = {
        0xFF6750A4, 0xFF625B71, 0xFF7D5260,
        0xFF006A60, 0xFF0061A4, 0xFF984061,
        0xFFB3261E, 0xFF386A20, 0xFF7D5700,
        0xFF000000, 0xFF666666, 0xFFFFFFFF
    };

    private M3ColorPicker() {
    }

    public interface OnColorSelectedListener {
        void onColorSelected(int color);
    }

    /**
     * Affiche le sélecteur de couleur.
     * La couleur est enregistrée uniquement avec "Enregistrer".
     */
    public static void show(
            final Context context,
            final int initialColor,
            final OnColorSelectedListener listener) {

        if (context == null) {
            return;
        }

        final Context appContext = context.getApplicationContext();
        final M3Colors c = M3Engine.getColors();
        final int[] selected = {0xFF000000 | initialColor};

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(context, 24), dp(context, 24),
                dp(context, 24), dp(context, 8));
        root.setBackground(M3Draw.solid(
                context, c.surfaceContainerHigh, M3Draw.R_CARD));

        // Titre et description
        root.addView(label(context, "Choisir une couleur", 22, c.onSurface, true));

        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        descParams.topMargin = dp(context, 6);
        descParams.bottomMargin = dp(context, 16);

        root.addView(
                label(context,
                        "Sélectionne une couleur ou saisis son code HEX.",
                        14, c.onSurfaceVariant, false),
                descParams);

        // Aperçu
        final GradientDrawable previewDrawable = M3Draw.shape(
                context,
                ColorStateList.valueOf(selected[0]),
                16f,
                ColorStateList.valueOf(c.outline),
                1f);

        View preview = new View(context);
        preview.setBackground(previewDrawable);

        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 64));
        previewParams.bottomMargin = dp(context, 12);

        root.addView(preview, previewParams);

        // Code HEX
        root.addView(label(context, "Code HEX", 14, c.onSurfaceVariant, false));

        final EditText hexInput = new EditText(context);
        hexInput.setSingleLine(true);
        hexInput.setHint("#6750A4");
        hexInput.setText(toHex(selected[0]));
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);

        M3TextField.outlined(hexInput, c);

        LinearLayout.LayoutParams hexParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 52));
        hexParams.topMargin = dp(context, 4);

        root.addView(hexInput, hexParams);

        // Palette
        LinearLayout.LayoutParams paletteLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        paletteLabelParams.topMargin = dp(context, 12);

        root.addView(
                label(context, "Palette", 14, c.onSurfaceVariant, false),
                paletteLabelParams);

        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(4);

        final GradientDrawable[] swatches = new GradientDrawable[COLORS.length];

        for (int i = 0; i < COLORS.length; i++) {

            final int color = COLORS[i];

            GradientDrawable d = new GradientDrawable();
            d.setShape(GradientDrawable.OVAL);
            d.setColor(color);
            swatches[i] = d;

            View swatch = new View(context);
            swatch.setBackground(d);
            swatch.setContentDescription(toHex(color));
            swatch.setClickable(true);
            swatch.setFocusable(true);

            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = dp(context, 44);
            p.height = dp(context, 44);
            p.setMargins(dp(context, 8), dp(context, 8),
                    dp(context, 8), dp(context, 8));

            grid.addView(swatch, p);

            final Context ctx = context;

            swatch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    selected[0] = color;
                    hexInput.setText(toHex(color));
                    previewDrawable.setColor(color);
                    mark(ctx, swatches, selected[0], c);
                }
            });
        }

        mark(context, swatches, selected[0], c);

        root.addView(grid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Aperçu en direct pendant la saisie
        final Context liveContext = context;

        hexInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int n) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int n) {
            }

            @Override
            public void afterTextChanged(Editable s) {

                try {
                    int parsed = 0xFF000000 | parseHex(s.toString());
                    selected[0] = parsed;
                    previewDrawable.setColor(parsed);
                    mark(liveContext, swatches, parsed, c);
                } catch (IllegalArgumentException ignored) {
                    // Saisie incomplète : on garde l'aperçu précédent
                }
            }
        });

        // Dialogue
        final AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(root)
                .setNegativeButton("Annuler", null)
                .setNeutralButton("Réinitialiser", null)
                .setPositiveButton("Enregistrer", null)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface ignored) {

                int[] ids = {
                        AlertDialog.BUTTON_POSITIVE,
                        AlertDialog.BUTTON_NEGATIVE,
                        AlertDialog.BUTTON_NEUTRAL
                };

                for (int id : ids) {
                    Button b = dialog.getButton(id);
                    b.setTextColor(c.primary);
                    b.setAllCaps(false);
                }

                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {

                                try {
                                    int parsed = 0xFF000000
                                            | parseHex(hexInput.getText()
                                            .toString().trim());

                                    M3ColorPickerStorage.saveColor(
                                            appContext, parsed);

                                    // Applique la couleur partout (écrans ouverts compris)
                                    M3Engine.setCustomColor(parsed, null);

                                    if (listener != null) {
                                        listener.onColorSelected(parsed);
                                    }

                                    dialog.dismiss();

                                } catch (IllegalArgumentException e) {

                                    Toast.makeText(
                                            context,
                                            "Code HEX invalide. Exemple : #6750A4",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });

                dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                        .setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                hexInput.setText(toHex(initialColor));
                            }
                        });
            }
        });

        dialog.show();
    }

    /** Conserve l'ancienne API. */
    public static int getSavedColor(Context context, int defaultColor) {
        return M3ColorPickerStorage.getSavedColor(context, defaultColor);
    }

    /** Conserve l'ancienne API. */
    public static void clearSavedColor(Context context) {
        M3ColorPickerStorage.clearSavedColor(context);
    }

    // --------------------------------------------------

    private static void mark(
            Context ctx,
            GradientDrawable[] swatches,
            int selectedColor,
            M3Colors c) {

        for (int i = 0; i < swatches.length; i++) {

            boolean on = (COLORS[i] & 0xFFFFFF) == (selectedColor & 0xFFFFFF);

            swatches[i].setStroke(
                    dp(ctx, on ? 3 : 1),
                    on ? c.onSurface : c.outlineVariant);
        }
    }

    private static TextView label(
            Context ctx, String text, float sp, int color, boolean bold) {

        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        return t;
    }

    /** Accepte #RGB, #ARGB, #RRGGBB et #AARRGGBB (avec ou sans #). */
    private static int parseHex(String value) {

        if (value == null) {
            throw new IllegalArgumentException("Code absent");
        }

        String hex = value.trim();

        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }

        // #RGB et #ARGB : chaque chiffre est doublé
        if (hex.length() == 3 || hex.length() == 4) {

            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < hex.length(); i++) {
                sb.append(hex.charAt(i)).append(hex.charAt(i));
            }

            hex = sb.toString();
        }

        if (hex.length() != 6 && hex.length() != 8) {
            throw new IllegalArgumentException("Longueur HEX invalide");
        }

        return Color.parseColor("#" + hex);
    }

    private static String toHex(int color) {
        return String.format(
                java.util.Locale.US, "#%06X", color & 0xFFFFFF);
    }

    private static int dp(Context context, float value) {
        return M3Draw.dp(context, value);
    }
}
