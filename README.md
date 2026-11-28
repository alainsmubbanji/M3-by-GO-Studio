# M3 by GO Studio LLC

![Statut](https://img.shields.io/badge/statut-alpha-orange) ![Licence](https://img.shields.io/badge/licence-Apache%202.0-blue) ![Android](https://img.shields.io/badge/Android-8.1%2B-green)

Couleurs Material 3 dynamiques pour Android, **sans la classe `DynamicColors` de Google**, pensées pour **Sketchware Pro**.

*English: dynamic Material 3 colors for Android that work on devices without Material You (Android 11 and below, and some Android 12+ devices), built without relying on Google's `DynamicColors`. Designed for Sketchware Pro. Alpha, tested on Android 10, 11, 12 and 14.*

<p>
  <img src="docs/images/demo-ambre-clair.jpg" width="240" alt="Palette ambre, mode clair">
  <img src="docs/images/demo-bleu-clair.jpg" width="240" alt="Palette bleue, mode clair">
</p>

## Pourquoi cette bibliothèque

`DynamicColors` n'existe que sur Android 12+ et ne fonctionne pas sur tous les appareils. Cette bibliothèque génère elle-même la palette Material 3 et l'applique aux écrans, avec le même résultat sur tous les appareils.

- La couleur vient du **fond d'écran**, d'une **image** ou d'une **couleur choisie** (code HEX ou sélecteur).
- La palette est complète (rôles Material 3) en **clair et en sombre**.
- Les écrans se **mettent à jour tout seuls** quand le fond d'écran, la couleur ou le mode changent.
- Les composants se colorent **sans écrire de code**, grâce à des tags (`android:tag="m3:outlined"`).

## Statut

**Alpha (1.0.0-alpha).** Testée sur **Android 10, 11, 12 et 14**. Les autres versions (8.1, 9, 13 et 15) suivent le même code mais n'ont pas été essayées.

| Version d'Android | Source de la couleur | Testé |
|---|---|---|
| 12 et plus | `getAllColors()` (méthode non publique, appelée par réflexion) noté par `SeedScorer` ; sinon couleur principale | Android 12 et 14 (le chemin `getAllColors` est à confirmer avec `getSeedSource()`) |
| 8.1 à 11 | couleur principale de `WallpaperColors` | Android 10 et 11 |
| Autre cas | lecture du fond d'écran (peut être refusée sur Android 13+) | non |

## Prérequis

- Un thème d'Activity Material : `Theme.Material3.DayNight.NoActionBar` (ou `Theme.MaterialComponents.*`).
- Material Components for Android (1.7 ou plus pour `MaterialSwitch`).
- `LoadingIndicator` demande une version récente de Material (1.14 alpha ou plus, à vérifier). Si votre version ne l'a pas, supprimez les lignes `LoadingIndicator` dans `M3Components.java` et `M3ProgressIndicator.java`.
- AndroidX Palette, CardView et DrawerLayout.

## Installation

Copiez le dossier `src/com/gostudio/m3` dans votre projet (dans Sketchware Pro : ajoutez les fichiers `.java` en tant que bibliothèque locale), puis ajoutez les dépendances ci-dessus.

## Démarrage rapide

Dans votre Activity, après `setContentView` :

```java
M3Engine.applyToActivitiesIfAvailable(getApplication());
M3Engine.apply(this);
```

La première ligne n'est nécessaire qu'une fois pour toute l'application.

## Colorer une vue

```
android:tag="m3:surfaceContainer"                          fond
android:tag="m3:bg=primaryContainer;text=onPrimaryContainer"
android:tag="m3:outlined"                                  style d'un composant
android:tag="m3:skip"                                      ne pas toucher à la vue
```

Colorés **d'office** : `MaterialSwitch`, `MaterialCheckBox`, `MaterialRadioButton`, `Slider`, indicateurs de progression, `Chip`, `FloatingActionButton`, barres et tiroirs de navigation, `MaterialToolbar`.

Par **tag** : boutons (`filled`, `tonal`, `elevated`, `outlined`, `text`), cartes (`filled`, `elevated`, `outlined`), champs (`filled`, `outlined`, `search`) et champs Material `TextInputLayout` (`filled`, `outlined`).

Par **code** : `M3Dialog`, `M3ColorPicker`, `M3Snackbar` et `M3BottomSheet`.

Toute la documentation est dans **[docs/GUIDE.md](docs/GUIDE.md)**. Un écran d'exemple complet se trouve dans [examples/M3DemoActivity.java](examples/M3DemoActivity.java).

## Limites connues

- Les couleurs sont très proches de celles de Google, sans être identiques au pixel près.
- Pas de variantes de schéma ni de niveaux de contraste.
- Non testée sur Android 8.1, 9, 13 ni 15.

## Signaler un problème

Ouvrez un ticket en indiquant la marque, le modèle et la version d'Android, ainsi que la valeur de `M3Engine.getSeedSource()` : cela permet de savoir quel chemin de la bibliothèque a été utilisé.

## Licence et crédits

Distribuée sous licence [Apache 2.0](LICENSE). Voir [NOTICE](NOTICE) pour les crédits.

Cette bibliothèque est **inspirée de Material Design 3** et fonctionne avec Material Components for Android. Elle est indépendante : elle n'est ni affiliée à Google ni approuvée par Google. Material Design et Android sont des marques de Google LLC.

Créée par Alain's Mubanji, [GO Studio](https://alainsmubbanji.github.io/GO-Studio/).