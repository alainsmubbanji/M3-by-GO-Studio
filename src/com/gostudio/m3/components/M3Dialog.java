package com.gostudio.m3.components;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.gostudio.m3.M3Colors;
import com.gostudio.m3.M3Engine;

/**
 * M3 by GO Studio LLC - M3Dialog V2
 * Boutons texte M3 (sans majuscules ni ombre, avec ripple),
 * largeur limitée comme sur Material 3.
 */
public class M3Dialog extends Dialog {

    private String titleText = "";
    private String messageText = "";
    private String positiveButtonText = "";
    private String negativeButtonText = "";

    private View.OnClickListener positiveListener;
    private View.OnClickListener negativeListener;

    private View customView;

    public M3Dialog(@NonNull Context context) {
        super(context);
    }

    public M3Dialog setTitle(String title) {
        this.titleText = title == null ? "" : title;
        return this;
    }

    public M3Dialog setMessage(String message) {
        this.messageText = message == null ? "" : message;
        return this;
    }

    public M3Dialog setPositiveButton(String text, View.OnClickListener listener) {
        this.positiveButtonText = text == null ? "" : text;
        this.positiveListener = listener;
        return this;
    }

    public M3Dialog setNegativeButton(String text, View.OnClickListener listener) {
        this.negativeButtonText = text == null ? "" : text;
        this.negativeListener = listener;
        return this;
    }

    public M3Dialog setCustomView(View view) {
        this.customView = view;
        return this;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        Window window = getWindow();

        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        M3Colors colors = M3Engine.getColors();

        LinearLayout rootLayout = new LinearLayout(getContext());
        rootLayout.setOrientation(LinearLayout.VERTICAL);

        int padding = M3Draw.dp(getContext(), 24);
        rootLayout.setPadding(padding, padding, padding, padding);

        GradientDrawable backgroundDrawable = new GradientDrawable();
        backgroundDrawable.setColor(colors.surfaceContainerHigh);
        backgroundDrawable.setCornerRadius(M3Draw.dp(getContext(), M3Draw.R_DIALOG));
        rootLayout.setBackground(backgroundDrawable);

        // 1. Titre
        if (!titleText.isEmpty()) {

            TextView titleView = new TextView(getContext());
            titleView.setText(titleText);
            titleView.setTextSize(24);
            titleView.setTextColor(colors.onSurface);
            titleView.setTypeface(null, android.graphics.Typeface.BOLD);

            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);

            if (!messageText.isEmpty() || customView != null) {
                titleParams.bottomMargin = M3Draw.dp(getContext(), 16);
            }

            rootLayout.addView(titleView, titleParams);
        }

        // 2. Message
        if (!messageText.isEmpty()) {

            TextView messageView = new TextView(getContext());
            messageView.setText(messageText);
            messageView.setTextSize(16);
            messageView.setTextColor(colors.onSurfaceVariant);

            rootLayout.addView(messageView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // 3. Vue personnalisée
        if (customView != null) {

            LinearLayout.LayoutParams customParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);

            customParams.topMargin = M3Draw.dp(getContext(), 16);

            // Une vue ne peut avoir qu'un parent
            if (customView.getParent() instanceof ViewGroup) {
                ((ViewGroup) customView.getParent()).removeView(customView);
            }

            rootLayout.addView(customView, customParams);
        }

        // 4. Boutons
        if (!positiveButtonText.isEmpty() || !negativeButtonText.isEmpty()) {

            LinearLayout buttonLayout = new LinearLayout(getContext());
            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
            buttonLayout.setGravity(android.view.Gravity.END);

            LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);

            containerParams.topMargin = M3Draw.dp(getContext(), 24);

            if (!negativeButtonText.isEmpty()) {

                Button negBtn = createM3Button(negativeButtonText, colors);

                negBtn.setOnClickListener(v -> {
                    if (negativeListener != null) negativeListener.onClick(v);
                    dismiss();
                });

                buttonLayout.addView(negBtn);
            }

            if (!positiveButtonText.isEmpty()) {

                Button posBtn = createM3Button(positiveButtonText, colors);

                posBtn.setOnClickListener(v -> {
                    if (positiveListener != null) positiveListener.onClick(v);
                    dismiss();
                });

                if (!negativeButtonText.isEmpty()) {
                    ((LinearLayout.LayoutParams) posBtn.getLayoutParams())
                            .leftMargin = M3Draw.dp(getContext(), 8);
                }

                buttonLayout.addView(posBtn);
            }

            rootLayout.addView(buttonLayout, containerParams);
        }

        setContentView(rootLayout);

        // Largeur : écran moins 48 dp, maximum 560 dp
        if (window != null) {

            int max = M3Draw.dp(getContext(), 560);
            int screen = getContext().getResources().getDisplayMetrics().widthPixels
                    - M3Draw.dp(getContext(), 48);

            window.setLayout(
                    Math.min(max, screen),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    /** Bouton texte M3 : couleur principale, ripple, sans majuscules. */
    private Button createM3Button(String text, M3Colors colors) {

        Context ctx = getContext();

        Button button = new Button(ctx);
        button.setText(text);
        button.setAllCaps(false);
        button.setStateListAnimator(null);

        button.setTextColor(M3Draw.states(
                colors.primary, M3Draw.content38(colors)));

        int padH = M3Draw.dp(ctx, 24);
        int padV = M3Draw.dp(ctx, 10);
        button.setPadding(padH, padV, padH, padV);

        button.setBackground(M3Draw.ripple(
                ctx,
                colors.primary,
                M3Draw.solid(ctx, Color.TRANSPARENT, M3Draw.R_PILL),
                M3Draw.R_PILL));

        button.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                M3Draw.dp(ctx, 40)));

        return button;
    }
}
