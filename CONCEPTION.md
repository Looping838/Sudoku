# Fiche de conception — Sudoku (v1.0)

**Auteurs :** Alexis COFFARD (Interface Graphique & Ergonomie) — Timothé LARBI (Moteur logique & Métier)

---

## 1. Architecture générale (MVC)

L'application est structurée selon une architecture **Modèle–Vue–Contrôleur (MVC)** en trois packages afin de séparer la logique métier de l'affichage graphique :

- **`controleur` (`Controleur`) :** point d'entrée de l'application (`main`). Il instancie `FrameJeu` et `Sudoku`, expose les accesseurs et actions nécessaires à l'IHM et empile les modifications de grille dans l'historique.
- **`metier` (`Case`, `Grille`, `Plateau`, `Sudoku`, `Pile`) :** contient l'état du jeu, la représentation hiérarchique du plateau ($3 \times 3$ blocs de $3 \times 3$ cases), la génération des grilles, les règles de placement et de victoire, la révélation d'indices et la gestion de l'annulation, sans dépendance Swing.
- **`ihm` (`FrameJeu`, `PanelAccueil`, `PanelChoixDiff`, `PanelJeu`, `PanelResultat`, `ConstantesIHM`) :** gère les écrans, les interactions utilisateur (clic, clic droit, glisser-déposer, raccourci `Ctrl + Z`, menu d'aide) et l'actualisation visuelle.

---

## 2. Choix techniques notables

### Structuration 4D et génération par backtracking (`Grille`, `Plateau` & `Sudoku`)
- Le plateau est modélisé par une matrice $3 \times 3$ d'objets `Grille` (les 9 blocs), chacun contenant une matrice $3 \times 3$ d'objets `Case`. Toute cellule est ainsi adressée de manière univoque par quatre coordonnées `(ligBloc, colBloc, ligCase, colCase)`.
- `Plateau.remplirGrille(0)` génère une grille complète valide de $81$ cases par **backtracking récursif**, en testant à chaque étape les chiffres de $1$ à $9$ mélangés via l'algorithme de **Fisher-Yates** (`melangerChiffres()`).
- La grille complète est sauvegardée dans `solution` (`int[9][9]`) pour permettre la vérification lors de la validation et la révélation d'indices exacts.
- La difficulté ajuste le nombre de cases masquées au départ, le nombre d'indices disponibles et le contrôle de saisie en temps réel :
  - **Facile (0) :** 40 cases masquées (41 révélées), **5 indices** disponibles, blocage préventif des conflits (ligne, colonne, bloc) avec flash rouge en cas de coup interdit.
  - **Moyen (1) :** 50 cases masquées (31 révélées), **3 indices** disponibles, blocage préventif des conflits avec flash rouge.
  - **Difficile (2) :** 58 cases masquées (23 révélées), **1 indice** disponible, aucun blocage préventif lors du placement ou de l'échange.

### Historique et annulation des coups (`Pile` & `Controleur`)
- Chaque action modifiable (`setNbrCase`, `effacerChiffre`, `echangerNbr`) est sérialisée sous forme de chaîne descriptive contenant l'opération, l'ancienne valeur et les coordonnées 4D, puis ajoutée dans la liste dynamique `Pile`.
- Lors d'une annulation (`depiler()` / `Ctrl + Z`), `decomposeur` analyse la dernière entrée et déclenche l'opération inverse via `Controleur` avec le drapeau `enCoursDAnnulation` actif afin d'éviter de ré-empiler l'action annulée.

### Affichage des cases, pavé dynamique et mode brouillon (`PanelJeu`)
- Chaque cellule jouable utilise un `CardLayout` comportant deux vues : `"VALEUR"` (chiffre principal en gras s'il est fixe/indice, en italique s'il est saisi par le joueur) et `"BROUILLON"` (grille $3 \times 3$ permettant d'activer ou retirer les candidats de $1$ à $9$ tant que la case est vide).
- Les boutons du pavé numérique (`JToggleButton`) affichent dynamiquement le nombre d'occurrences restantes à placer (`9 - getNbOccurrences(n)`) et se grisent automatiquement dès qu'un chiffre atteint 9 placements (`estComplet`).
- Les chiffres saisis par le joueur ne sont colorés en vert (correct) ou rouge (erroné) qu'après un clic sur **Valider**, dans la limite de **3 validations** (`NB_VALIDATIONS_MAX = 3`) par partie.

### Déploiement et portabilité (`Sudoku.sh` & `Dockerfile`)
- Le script `Sudoku.sh` automatise la compilation via `@compile.list` vers `bin/` puis le lancement de `controleur.Controleur`.
- Le `Dockerfile` s'appuie sur `eclipse-temurin:21-jdk` et installe les bibliothèques X11 (`libxext6`, `libxrender1`, `libxtst6`, `libxi6`, `libxcursor1`), les polices (`fontconfig`, `fonts-liberation`, `fonts-noto-core`) et `adwaita-icon-theme` pour garantir un rendu graphique et un curseur fidèles lors du transfert X11.