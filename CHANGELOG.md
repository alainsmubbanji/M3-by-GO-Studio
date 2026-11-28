# Journal des versions

Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/).

## [1.0.0-alpha] - 2026-11-16

Première version publique. Testée sur Android 10, 11, 12 et 14.

### Ajouté

- **Moteur** (`M3Engine`) : palette Material 3 complète en clair et en sombre à partir d'une couleur de départ, sans dépendre de la classe `DynamicColors` de Google.
- **Génération des couleurs** : `GoTonal` (teinte, chroma, tonalité en LCh) et `PaletteGenerator`, sans Material Components.
- **Choix du seed** : `SeedScorer`, inspiré du principe de l'algorithme *Score* de Material (fréquence des teintes, chroma, teintes bien différentes).
- **Sources de couleur** : fond d'écran (`WallpaperColors` sur Android 8.1+, notation de `getAllColors()` sur Android 12+ (appelée par réflexion, avec repli sur la couleur principale), lecture du bitmap en dernier recours), image, couleur choisie (code HEX ou sélecteur).
- **Suivi** : détection du changement de fond d'écran, mode clair / sombre / système, cache de la dernière palette, écouteurs permanents.
- **Application automatique** (`M3Applier`) : `applyToActivitiesIfAvailable`, fond de fenêtre, barres système, tags `m3:` et styles par composant.
- **Composants** : switch, case à cocher, bouton radio, slider, indicateurs de progression, chip, FAB, barres et tiroirs de navigation, barre du haut (colorés d'office) ; boutons, cartes, champs de texte et champs Material `TextInputLayout` (par tag) ; dialogue, sélecteur de couleur, snackbar et feuille du bas (par code).
- **Image vers thème en un appel** : `M3Engine.applyImage(bitmap, persist, listener)`. Le fond d'écran et les images passent par la même analyse (`ImageColorAnalyzer.analyzeSync`).
- **Diagnostic** : `M3Engine.getSeedSource()` indique d'où vient la couleur de départ.
- `M3Version` : numéro de version de la bibliothèque.

### Limites connues

- Les couleurs sont très proches de celles de Google, sans être identiques au pixel près.
- Pas de variantes de schéma ni de niveaux de contraste.
- Non testée sur Android 8.1, 9, 13 ni 15.
- `M3TextInput`, `M3Snackbar` et `M3BottomSheet` n'ont pas encore été testés sur appareil.
- `LoadingIndicator` demande une version récente de Material Components.