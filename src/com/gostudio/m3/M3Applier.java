package com.gostudio.m3;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * M3 by GO Studio LLC - M3Applier
 *
 * Notre équivalent de DynamicColors.applyToActivitiesIfAvailable().
 *
 * Pour chaque Activity, automatiquement :
 *  - fond de la fenêtre, barre d'état et barre de navigation
 *  - composants enregistrés (MaterialSwitch, ...) colorés d'office
 *  - couleurs des vues portant un tag "m3:..." (prioritaire)
 *  - mise à jour quand le fond d'écran, la couleur ou le mode changent
 *
 * Syntaxe des tags (android:tag ou view.setTag) :
 *   "m3:surfaceContainer"                      (raccourci = fond)
 *   "m3:bg=primaryContainer;text=onPrimaryContainer"
 *   Propriétés : bg, text, hint, tint, stroke
 *   Rôles : tous les champs de M3Colors (primary, onSurface, outline...)
 *   "m3:skip" : la vue (et son composant) garde ses couleurs d'origine
 *   "m3:outlined", "m3:tonal", "m3:style=filled" : style d'un composant
 *   (voir M3Components pour la liste)
 *   "m3:style=outlined" : variante d'un composant (Button, Card, EditText...)
 */
public final class M3Applier {

    public static final String TAG_PREFIX = "m3:";

    /** Permet d'exclure certaines Activity. */
    public interface Filter {
        boolean shouldApply(Activity activity);
    }

    private static boolean registered = false;
    private static boolean applyWindow = true;
    private static boolean applySystemBars = true;
    private static Filter filter;

    private static final List<WeakReference<Activity>> ACTIVITIES =
            new ArrayList<WeakReference<Activity>>();

    private static final M3Engine.OnThemeReadyListener THEME_LISTENER =
            new M3Engine.OnThemeReadyListener() {

        @Override
        public void onReady(M3Colors colors) {

            for (Activity a : aliveActivities()) {
                apply(a);
            }
        }
    };

    private M3Applier() {
    }

    // --------------------------------------------------
    // COMPOSANTS (MaterialSwitch, MaterialButton, ...)
    // --------------------------------------------------

    /** Applique la palette à un type de vue précis. */
    public interface Binder {
        void apply(View view, M3Colors colors);
    }

    private static final class Entry {

        final Class<? extends View> type;
        final Binder binder;
        final boolean auto;

        Entry(Class<? extends View> type, Binder binder, boolean auto) {
            this.type = type;
            this.binder = binder;
            this.auto = auto;
        }
    }

    private static final Entry NO_ENTRY = new Entry(
            View.class,
            new Binder() {
                @Override
                public void apply(View view, M3Colors colors) {
                }
            },
            false
    );

    private static final List<Entry> ENTRIES = new ArrayList<Entry>();

    private static final java.util.HashMap<Class<?>, Entry> ENTRY_CACHE =
            new java.util.HashMap<Class<?>, Entry>();

    /** Composant coloré automatiquement (toutes les vues de ce type). */
    public static void register(
            Class<? extends View> type,
            Binder binder) {

        register(type, binder, true);
    }

    /**
     * Enregistre un composant.
     *
     * autoApply = true  : toutes les vues de ce type sont colorées.
     * autoApply = false : seulement celles dont le tag contient
     *                     "style=..." (le design Sketchware reste intact).
     *
     * Une vue est associée à l'inscription la plus récente dont le type
     * lui correspond : inscrivez d'abord les types généraux (Button),
     * ensuite les types précis (MaterialCheckBox).
     */
    public static synchronized void register(
            Class<? extends View> type,
            Binder binder,
            boolean autoApply) {

        if (type == null || binder == null) {
            return;
        }

        ENTRIES.add(0, new Entry(type, binder, autoApply));
        ENTRY_CACHE.clear();
    }

    private static synchronized Entry findEntry(Class<?> cls) {

        Entry cached = ENTRY_CACHE.get(cls);

        if (cached != null) {
            return cached == NO_ENTRY ? null : cached;
        }

        for (Entry e : ENTRIES) {

            if (e.type.isAssignableFrom(cls)) {
                ENTRY_CACHE.put(cls, e);
                return e;
            }
        }

        ENTRY_CACHE.put(cls, NO_ENTRY);
        return null;
    }

    private static void bindComponent(View view, M3Colors c) {

        Entry entry = findEntry(view.getClass());

        if (entry == null) {
            return;
        }

        // Composant "sur demande" : il faut un tag style=...
        if (!entry.auto && styleOf(view) == null) {
            return;
        }

        try {
            entry.binder.apply(view, c);
        } catch (RuntimeException e) {
            // Un composant défaillant ne doit jamais planter l'application
        }
    }

    /**
     * Variante demandée par le tag ("m3:style=outlined"), ou null.
     * Utilisée par les composants (M3Button, M3Card, ...).
     */
    public static String styleOf(View view) {

        if (view == null) {
            return null;
        }

        Object tag = view.getTag();

        if (!(tag instanceof String)
                || !((String) tag).startsWith(TAG_PREFIX)) {
            return null;
        }

        String spec = ((String) tag).substring(TAG_PREFIX.length());

        for (String pair : spec.split(";")) {

            pair = pair.trim();

            if (pair.startsWith("style=")) {

                String value = pair.substring(6).trim();

                return value.length() == 0 ? null : value;
            }
        }

        return null;
    }

    // --------------------------------------------------
    // STYLES PAR TAG (m3:outlined, m3:tonal, ...)
    // --------------------------------------------------

    private static final java.util.HashMap<String, List<Entry>> STYLES =
            new java.util.HashMap<String, List<Entry>>();

    /**
     * Enregistre un style de composant, activé par android:tag="m3:nom".
     * Le même nom peut exister pour plusieurs types de vues.
     */
    public static synchronized void registerStyle(
            String name,
            Class<? extends View> type,
            Binder binder) {

        if (name == null || type == null || binder == null) {
            return;
        }

        List<Entry> list = STYLES.get(name);

        if (list == null) {
            list = new ArrayList<Entry>();
            STYLES.put(name, list);
        }

        list.add(0, new Entry(type, binder, false));
    }

    private static synchronized boolean applyStyle(
            View view,
            String name,
            M3Colors c) {

        List<Entry> list = STYLES.get(name);

        if (list == null) {
            return false;
        }

        for (Entry e : list) {

            if (e.type.isInstance(view)) {

                try {
                    e.binder.apply(view, c);
                } catch (RuntimeException ex) {
                    // Un style défaillant ne doit jamais planter l'application
                }

                return true;
            }
        }

        return false;
    }

    // --------------------------------------------------
    // ACTIVATION AUTOMATIQUE
    // --------------------------------------------------

    /** À appeler une seule fois (Application ou première Activity). */
    public static synchronized void applyToActivitiesIfAvailable(
            Application application) {

        if (application == null || registered) {
            return;
        }

        registered = true;

        // Composants M3 reconnus automatiquement (MaterialSwitch, ...)
        try {
            com.gostudio.m3.components.M3Components.registerDefaults();
        } catch (Throwable ignored) {
            // Material Components absent : seuls les tags fonctionnent
        }

        // Palette en cache tout de suite, analyse du fond d'écran ensuite
        M3Engine.initialize(application, null);
        M3Engine.observeWallpaperChanges(application);
        M3Engine.addThemeListener(THEME_LISTENER);

        application.registerActivityLifecycleCallbacks(new Callbacks());
    }

    public static void setFilter(Filter f) {
        filter = f;
    }

    public static void setApplyWindow(boolean enabled) {
        applyWindow = enabled;
    }

    public static void setApplySystemBars(boolean enabled) {
        applySystemBars = enabled;
    }

    // --------------------------------------------------
    // APPLICATION MANUELLE
    // --------------------------------------------------

    /** Applique la palette courante à une Activity (fenêtre + vues). */
    public static void apply(Activity activity) {

        if (activity == null || !allowed(activity)) {
            return;
        }

        Window window = activity.getWindow();

        if (window == null) {
            return;
        }

        M3Colors c = M3Engine.getColors();

        applyWindowStyle(window, c);
        apply(window.getDecorView(), c);
    }

    /** Applique la palette courante à un arbre de vues (dialog, fragment...). */
    public static void apply(View root) {
        apply(root, M3Engine.getColors());
    }

    public static void apply(View root, M3Colors c) {

        if (root == null || c == null) {
            return;
        }

        Object tag = root.getTag();
        String spec = null;

        if (tag instanceof String
                && ((String) tag).startsWith(TAG_PREFIX)) {

            spec = ((String) tag).substring(TAG_PREFIX.length()).trim();
        }

        // "m3:skip" : cette vue garde ses couleurs d'origine
        boolean skip = "skip".equals(spec);

        if (!skip) {

            // 1. Composant reconnu (MaterialSwitch, ...)
            bindComponent(root, c);

            // 2. Tag : prioritaire sur le composant
            if (spec != null && spec.length() > 0) {
                applyTag(root, spec, c);
            }
        }

        if (root instanceof ViewGroup) {

            ViewGroup group = (ViewGroup) root;

            for (int i = 0; i < group.getChildCount(); i++) {
                apply(group.getChildAt(i), c);
            }
        }
    }

    // --------------------------------------------------
    // FENÊTRE ET BARRES SYSTÈME
    // --------------------------------------------------

    private static void applyWindowStyle(Window w, M3Colors c) {

        if (applyWindow) {
            w.setBackgroundDrawable(new ColorDrawable(c.background));
        }

        if (!applySystemBars) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 21) {

            w.addFlags(WindowManager.LayoutParams
                    .FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

            w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                    | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);

            w.setStatusBarColor(c.surface);
            w.setNavigationBarColor(c.surfaceContainer);
        }

        // Icônes sombres sur fond clair, claires sur fond sombre
        if (Build.VERSION.SDK_INT >= 23) {

            View decor = w.getDecorView();
            int flags = decor.getSystemUiVisibility();

            int bits = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;

            if (Build.VERSION.SDK_INT >= 26) {
                bits |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }

            flags = c.dark ? (flags & ~bits) : (flags | bits);

            decor.setSystemUiVisibility(flags);
        }
    }

    // --------------------------------------------------
    // TAGS
    // --------------------------------------------------

    private static void applyTag(View v, String spec, M3Colors c) {

        String[] pairs = spec.split(";");

        for (String pair : pairs) {

            pair = pair.trim();

            if (pair.length() == 0) {
                continue;
            }

            String key;
            String roleName;

            int eq = pair.indexOf('=');

            if (eq < 0) {
                key = "bg";
                roleName = pair;
            } else {
                key = pair.substring(0, eq).trim();
                roleName = pair.substring(eq + 1).trim();
            }

            if ("style".equals(key)) {
                applyStyle(v, roleName, c);
                continue;
            }

            Integer color = role(c, roleName);

            if (color != null) {
                applyProperty(v, key, color.intValue());
            } else if (eq < 0) {
                // Pas un rôle : peut-être un style ("m3:outlined")
                applyStyle(v, roleName, c);
            }
        }
    }

    private static void applyProperty(View v, String key, int color) {

        if ("bg".equals(key)) {

            setBackgroundKeepShape(v, color);

        } else if ("text".equals(key)) {

            if (v instanceof TextView) {
                ((TextView) v).setTextColor(color);
            }

        } else if ("hint".equals(key)) {

            if (v instanceof TextView) {
                ((TextView) v).setHintTextColor(color);
            }

        } else if ("tint".equals(key)) {

            applyTint(v, color);

        } else if ("stroke".equals(key)) {

            int width = Math.max(1, Math.round(
                    v.getResources().getDisplayMetrics().density));

            setStroke(v.getBackground(), width, color);
        }
    }

    private static void applyTint(View v, int color) {

        if (Build.VERSION.SDK_INT < 21) {
            return;
        }

        ColorStateList csl = ColorStateList.valueOf(color);

        if (v instanceof ImageView) {

            ((ImageView) v).setImageTintList(csl);

        } else if (v instanceof CompoundButton) {

            ((CompoundButton) v).setButtonTintList(csl);

        } else if (v instanceof ProgressBar) {

            ProgressBar p = (ProgressBar) v;
            p.setProgressTintList(csl);
            p.setIndeterminateTintList(csl);

            if (v instanceof SeekBar) {
                ((SeekBar) v).setThumbTintList(csl);
            }
        }
    }

    /**
     * Change la couleur du fond en gardant les coins arrondis
     * et l'effet ripple des formes (GradientDrawable).
     */
    private static void setBackgroundKeepShape(View v, int color) {

        Drawable bg = v.getBackground();

        if (bg == null || bg instanceof ColorDrawable) {
            v.setBackgroundColor(color);
            return;
        }

        if (tintShape(bg, color)) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 21) {
            v.setBackgroundTintList(ColorStateList.valueOf(color));
        } else {
            v.setBackgroundColor(color);
        }
    }

    private static boolean tintShape(Drawable d, int color) {

        if (d instanceof GradientDrawable) {
            ((GradientDrawable) d.mutate()).setColor(color);
            return true;
        }

        if (d instanceof ColorDrawable) {
            ((ColorDrawable) d.mutate()).setColor(color);
            return true;
        }

        if (d instanceof LayerDrawable) {

            LayerDrawable layers = (LayerDrawable) d.mutate();
            boolean changed = false;

            for (int i = 0; i < layers.getNumberOfLayers(); i++) {

                if (layers.getId(i) == android.R.id.mask) {
                    continue;
                }

                if (tintShape(layers.getDrawable(i), color)) {
                    changed = true;
                }
            }

            return changed;
        }

        return false;
    }

    private static void setStroke(Drawable d, int width, int color) {

        if (d instanceof GradientDrawable) {

            ((GradientDrawable) d.mutate()).setStroke(width, color);

        } else if (d instanceof LayerDrawable) {

            LayerDrawable layers = (LayerDrawable) d.mutate();

            for (int i = 0; i < layers.getNumberOfLayers(); i++) {

                if (layers.getId(i) != android.R.id.mask) {
                    setStroke(layers.getDrawable(i), width, color);
                }
            }
        }
    }

    // --------------------------------------------------
    // RÔLES
    // --------------------------------------------------

    private static Integer role(M3Colors c, String name) {

        switch (name) {

            case "primary": return c.primary;
            case "onPrimary": return c.onPrimary;
            case "primaryContainer": return c.primaryContainer;
            case "onPrimaryContainer": return c.onPrimaryContainer;

            case "secondary": return c.secondary;
            case "onSecondary": return c.onSecondary;
            case "secondaryContainer": return c.secondaryContainer;
            case "onSecondaryContainer": return c.onSecondaryContainer;

            case "tertiary": return c.tertiary;
            case "onTertiary": return c.onTertiary;
            case "tertiaryContainer": return c.tertiaryContainer;
            case "onTertiaryContainer": return c.onTertiaryContainer;

            case "accent": return c.accent;

            case "background": return c.background;
            case "onBackground": return c.onBackground;
            case "surface": return c.surface;
            case "onSurface": return c.onSurface;
            case "surfaceTint": return c.surfaceTint;
            case "surfaceVariant": return c.surfaceVariant;
            case "onSurfaceVariant": return c.onSurfaceVariant;

            case "surfaceDim": return c.surfaceDim;
            case "surfaceBright": return c.surfaceBright;
            case "surfaceContainerLowest": return c.surfaceContainerLowest;
            case "surfaceContainerLow": return c.surfaceContainerLow;
            case "surfaceContainer": return c.surfaceContainer;
            case "surfaceContainerHigh": return c.surfaceContainerHigh;
            case "surfaceContainerHighest": return c.surfaceContainerHighest;

            case "inverseSurface": return c.inverseSurface;
            case "inverseOnSurface": return c.inverseOnSurface;
            case "inversePrimary": return c.inversePrimary;

            case "outline": return c.outline;
            case "outlineVariant": return c.outlineVariant;

            case "error": return c.error;
            case "onError": return c.onError;
            case "errorContainer": return c.errorContainer;
            case "onErrorContainer": return c.onErrorContainer;

            case "success": return c.success;
            case "onSuccess": return c.onSuccess;
            case "successContainer": return c.successContainer;
            case "onSuccessContainer": return c.onSuccessContainer;

            case "warning": return c.warning;
            case "onWarning": return c.onWarning;
            case "warningContainer": return c.warningContainer;
            case "onWarningContainer": return c.onWarningContainer;

            case "info": return c.info;
            case "onInfo": return c.onInfo;
            case "infoContainer": return c.infoContainer;
            case "onInfoContainer": return c.onInfoContainer;

            case "disabled": return c.disabled;
            case "onDisabled": return c.onDisabled;

            case "scrim": return c.scrim;
            case "shadow": return c.shadow;

            case "transparent": return 0;

            default: return null;
        }
    }

    // --------------------------------------------------
    // SUIVI DES ACTIVITÉS
    // --------------------------------------------------

    private static boolean allowed(Activity a) {
        return filter == null || filter.shouldApply(a);
    }

    private static synchronized void track(Activity a) {

        for (WeakReference<Activity> ref : ACTIVITIES) {
            if (ref.get() == a) {
                return;
            }
        }

        ACTIVITIES.add(new WeakReference<Activity>(a));
    }

    private static synchronized void untrack(Activity a) {

        for (int i = ACTIVITIES.size() - 1; i >= 0; i--) {

            Activity item = ACTIVITIES.get(i).get();

            if (item == null || item == a) {
                ACTIVITIES.remove(i);
            }
        }
    }

    private static synchronized List<Activity> aliveActivities() {

        List<Activity> list = new ArrayList<Activity>();

        for (int i = ACTIVITIES.size() - 1; i >= 0; i--) {

            Activity item = ACTIVITIES.get(i).get();

            if (item == null) {
                ACTIVITIES.remove(i);
            } else {
                list.add(item);
            }
        }

        return list;
    }

    private static final class Callbacks
            implements Application.ActivityLifecycleCallbacks {

        @Override
        public void onActivityCreated(Activity a, Bundle state) {

            if (!allowed(a)) {
                return;
            }

            // Mode clair/sombre changé depuis la dernière palette ?
            if (M3Engine.isDark() != M3Engine.getColors().dark) {
                M3Engine.onConfigurationChanged(a, null);
            }

            // Fond de fenêtre tout de suite : pas de flash
            Window w = a.getWindow();

            if (w != null) {
                applyWindowStyle(w, M3Engine.getColors());
            }
        }

        @Override
        public void onActivityStarted(Activity a) {

            if (allowed(a)) {
                track(a);
                apply(a);
            }
        }

        @Override
        public void onActivityResumed(Activity a) {

            if (allowed(a)) {
                apply(a);
            }
        }

        @Override
        public void onActivityPaused(Activity a) {
        }

        @Override
        public void onActivityStopped(Activity a) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity a, Bundle out) {
        }

        @Override
        public void onActivityDestroyed(Activity a) {
            untrack(a);
        }
    }
}
