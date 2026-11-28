# M3 by GO Studio LLC : guide d'utilisation

Bibliothèque Android de couleurs Material 3, pensée pour Sketchware Pro. Elle génère une palette à partir du fond d'écran, d'une image ou d'une couleur choisie, puis l'applique automatiquement aux écrans. Elle ne dépend pas de la classe `DynamicColors` de Google.

**Testé sur** : Android 10, 11, 12 et 14. Les autres versions (8.1, 9, 13 et 15) suivent le même code mais n'ont pas été essayées.

## 1. Prérequis

- Le thème de l'Activity doit être un thème Material (`Theme.Material3.DayNight.NoActionBar` ou `Theme.MaterialComponents.*`). Sinon `MaterialSwitch`, `Chip` et `Slider` font planter l'écran.
- Dépendances : Material Components (1.7 ou plus), AndroidX Palette, CardView, DrawerLayout.
- `LoadingIndicator` demande une version récente de Material (1.14 alpha ou plus, à vérifier). Si votre version ne l'a pas, supprimez les lignes `LoadingIndicator` dans `M3Components.java` et `M3ProgressIndicator.java`.
- Fichiers : copiez le dossier `src/com/gostudio/m3` (classes du moteur et dossier `components`).

## 2. Démarrage rapide

Dans `initializeLogic()`, après `setContentView` :

```java
M3Engine.applyToActivitiesIfAvailable(getApplication());
M3Engine.apply(this);
```

La première ligne n'est nécessaire qu'une seule fois pour toute l'application : les autres Activity suivent d'elles-mêmes. Elle colore la fenêtre, les barres système et les composants, puis met tout à jour quand le fond d'écran, la couleur ou le mode clair/sombre changent.

## 3. Colorer une vue avec un tag

Donnez un tag à la vue (`android:tag` ou `view.setTag(...)`).

| Tag | Effet |
|---|---|
| `m3:surfaceContainer` | fond de la vue (raccourci) |
| `m3:bg=primaryContainer;text=onPrimaryContainer` | fond et texte |
| `m3:tint=primary` | icône, case, radio, progression |
| `m3:outlined` | style d'un composant |
| `m3:style=tonal` | même chose, écriture longue |
| `m3:skip` | la vue garde ses couleurs d'origine |

Propriétés : `bg` (garde les coins arrondis), `text`, `hint`, `tint`, `stroke` (contour de 1 dp), `style`. On sépare plusieurs propriétés par `;`.

### Rôles disponibles

`primary`, `secondary`, `tertiary`, `accent`, leurs `on...` et `...Container` ; `background`, `surface`, `surfaceVariant`, `surfaceTint`, `surfaceDim`, `surfaceBright`, `surfaceContainerLowest` à `surfaceContainerHighest`, et leurs `on...` ; `inverseSurface`, `inverseOnSurface`, `inversePrimary` ; `outline`, `outlineVariant` ; `error`, `success`, `warning`, `info` (avec `on...`, `...Container`, `on...Container`) ; `disabled`, `onDisabled` ; `scrim`, `shadow` ; `transparent`.

### Styles par composant

| Composant | Styles |
|---|---|
| Button, MaterialButton | `filled`, `tonal`, `elevated`, `outlined`, `text` |
| CardView, MaterialCardView | `filled`, `elevated`, `outlined` |
| EditText | `filled`, `outlined`, `search`, `searchCompact` |
| TextInputLayout (champ Material) | `filled`, `outlined` |
| Chip | `selected`, `icon` |
| FloatingActionButton, MaterialCheckBox, MaterialRadioButton, Slider | `secondary` |
| NavigationBarView (BottomNavigationView) | `primary` |
| MaterialToolbar | `elevated` |

## 4. Composants colorés automatiquement

Sans aucun tag : `MaterialSwitch`, `MaterialCheckBox`, `MaterialRadioButton`, `Slider`, `CircularProgressIndicator`, `LinearProgressIndicator`, `LoadingIndicator`, `Chip`, `FloatingActionButton`, `NavigationBarView`, `NavigationView`, `MaterialToolbar`.

Les boutons, cartes et champs ne sont pas automatiques, pour ne pas repeindre vos designs : ils attendent un tag de style.

### Snackbar et feuille du bas

Ces deux composants sont créés par le code, pas par le designer :

```java
M3Snackbar.show(vue, "Message");
M3Snackbar.show(vue, "Message supprimé", "Annuler", ecouteur);

M3BottomSheet.show(this, maVueDeContenu);
```

La snackbar utilise `inverseSurface`, `inverseOnSurface` et `inversePrimary`. La feuille du bas a un fond `surfaceContainerLow` et une poignée ; ses coins arrondis viennent du thème Material de l'Activity, et les vues taguées `m3:` qu'elle contient sont colorées.

## 5. Lire les couleurs et réagir aux changements

```java
M3Colors c = M3Engine.getColors();
maVue.setBackgroundColor(c.surfaceContainer);

M3Engine.addThemeListener(ecouteur);     // dans onCreate
M3Engine.removeThemeListener(ecouteur);  // dans onDestroy
```

Pour une vue créée après le démarrage (dialogue, fragment, ligne de liste) : `M3Engine.apply(maVue);`

## 6. Choisir la source des couleurs

| Besoin | Appel |
|---|---|
| Couleur choisie par l'utilisateur | `M3ColorPicker.show(this, M3Engine.getSeedColor(), null)` ou `M3Engine.setCustomColor(0xFF006A60, null)` |
| Retour au fond d'écran | `M3Engine.useWallpaperColors(true, null)` |
| Couleur d'une image, en un appel | `M3Engine.applyImage(bitmap, true, null)` (`true` : la couleur est enregistrée ; `false` : valable jusqu'au redémarrage) |
| Couleur d'une image, en deux temps (pour voir la palette avant) | `M3Engine.analyzeImage(bitmap, ...)` puis `M3Engine.applyImagePalette(palette, null)` |
| Mode clair, sombre ou système | `M3Engine.setThemeMode(M3Engine.MODE_LIGHT, null)` (ou `MODE_DARK`, `MODE_SYSTEM`) |

Une couleur choisie reste prioritaire sur le fond d'écran. Si l'Activity déclare `android:configChanges="uiMode"`, appelez `M3Engine.onConfigurationChanged(this, null)` dans `onConfigurationChanged`.

`applyImagePalette` coupe le suivi du fond d'écran pour toute l'application : pour revenir au fond d'écran, appelez `useWallpaperColors(true, null)`.

## 7. D'où vient la couleur de départ

| Appareil | Source |
|---|---|
| Android 12 et plus | `getAllColors()` de `WallpaperColors` (méthode non publique, appelée par réflexion), noté par `SeedScorer` ; si le système la bloque, couleur principale de `WallpaperColors` |
| Android 8.1 à 11 | couleur principale de `WallpaperColors` |
| Sinon | lecture du fond d'écran avec `SeedScorer` (peut être refusée sur Android 13+) |
| Fond gris ou illisible | violet par défaut, ou couleur choisie |

`M3Engine.getSeedSource()` indique le chemin utilisé : pratique pour tester. Sur Android 12 et plus, « WallpaperColors.getAllColors + SeedScorer » confirme que la notation complète a fonctionné ; « getAllColors indisponible » signale le repli.

## 8. Réglages avancés

- `M3Applier.setFilter(...)` : exclut des Activity.
- `M3Applier.setApplyWindow(false)` et `setApplySystemBars(false)` : coupent le fond de fenêtre ou les barres système.
- `M3Applier.register(...)` et `registerStyle(...)` : ajoutent vos propres composants.
- `M3Engine.stopObservingWallpaper()` : arrête l'écoute du fond d'écran.
- `M3Version.VERSION` : version de la bibliothèque embarquée.
- Les rayons des composants (en dp) se règlent dans `M3Draw`.

## 9. Dépannage

- **L'écran plante au lancement** : le thème n'est pas un thème Material.
- **Un tag n'a aucun effet** : vérifiez qu'il commence par `m3:` et que le nom du rôle ou du style est exact (majuscules comprises).
- **Les couleurs restent violettes** : le fond d'écran n'a pas pu être lu ; consultez `getSeedSource()` et proposez le sélecteur de couleur.
- **Les barres système ne changent pas de couleur** : sur Android 15 avec un targetSdk 35, le mode bord à bord est imposé.
- **Une vue ne suit pas la palette** : elle a probablement été créée après le démarrage ; appelez `M3Engine.apply(vue)`.

## 10. Limites connues

- Les couleurs sont très proches de celles de Google, sans être identiques au pixel près.
- Pas de variantes de schéma ni de niveaux de contraste.
- Non testé sur Android 8.1, 9, 13 ni 15.
