# Sudoku (Version 1.0)

Sudoku est un jeu de réflexion développé en Java Swing. L'objectif est de remplir une grille de 9×9 cases (divisée en 9 blocs de 3×3) avec les chiffres de 1 à 9, de manière à ce que chaque chiffre n'apparaisse qu'une seule fois par ligne, par colonne et par bloc 3×3.

Le projet suit une architecture de type MVC (Modèle-Vue-Contrôleur) :

  - **Metier** : contient les règles du jeu, les cases, les blocs 3×3, la gestion du plateau, la génération de grille par backtracking, la solution complète et l'historique d'annulation (`Pile`).

  - **Controleur** : fait le lien entre l'interface utilisateur et le moteur métier.

  - **IHM** : gère l'interface graphique conçue avec Java Swing.


## Règles du jeu

  - Une grille complète de 9×9 est générée aléatoirement, puis un certain nombre de cases sont masquées selon le niveau de difficulté choisi.

  - Les chiffres initiaux (en gras) et les indices révélés sont verrouillés et ne peuvent pas être modifiés.

  - Le joueur sélectionne un chiffre disponible sur le pavé numérique et le place dans une case vide (ou note ses candidats en mode brouillon).

  - La partie est gagnée lorsque les 81 cases sont correctement remplies et validées (dans la limite de 3 essais de validation).


## Fonctionnalités

  - Interface graphique fluide sous Java Swing (accueil, choix de difficulté, plateau de jeu, menu d'aide et écran de résultat).

  - Trois niveaux de difficulté :
    - **Facile** : 41 cases révélées au départ, 5 indices disponibles et blocage préventif des doublons (ligne, colonne, bloc).
    - **Moyen** : 31 cases révélées au départ, 3 indices disponibles et blocage préventif des doublons.
    - **Difficile** : 23 cases révélées au départ, 1 indice disponible et saisie libre sans blocage préventif.

  - Génération aléatoire d'une grille valide par backtracking récursif et mélange de Fisher-Yates.

  - Compteur dynamique des occurrences restantes sur chaque bouton du pavé numérique (grisé automatiquement une fois les 9 exemplaires placés).

  - Mode brouillon pour annoter plusieurs chiffres candidats dans les cases vides.

  - Glisser-déposer depuis le pavé numérique, permutation rapide de deux cases modifiables, effacement par clic droit ou outil gomme, et annulation des coups (`Ctrl + Z` ou bouton Annuler).

  - Validation de la grille avec coloration des cases justes (vert) et erronées (rouge), chronomètre de partie et détection de victoire ou de défaite.


## Prérequis

  - **Java JDK 17 ou supérieur** (utilisation des expressions `switch` et du filtrage de motif `instanceof`).

  - Un terminal ou un IDE (VS Code, IntelliJ, Eclipse) configuré pour Java.

  - *(Optionnel)* Docker avec accès au serveur graphique X11 pour l'exécution en conteneur.


## Lancement du jeu

Depuis la racine du projet dans un terminal :

```bash
# Exécution classique de l'application
./Sudoku.sh
```

```bash
# Construction et exécution avec Docker (affichage X11)
xhost +local:docker
docker build -t sudoku . && docker run --rm -e DISPLAY=$DISPLAY -e XCURSOR_THEME=Adwaita -e XCURSOR_SIZE=24 -v /tmp/.X11-unix:/tmp/.X11-unix sudoku
```

## Documentation et architecture

Pour plus de détails sur l'architecture MVC, la génération de grille, la pile d'annulation et le mode brouillon, consultez la [fiche de conception](CONCEPTION.md).
  
  - Diagramme de classes UML : disponible dans `images/Sudoku_UML.png`.

  - Javadoc : générable via `javadoc -d doc -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -author -version @compile.list`.

## Rôle des classes principales

  - `controleur.Controleur` : point d'entrée du programme (`main`), initialise le métier et l'interface et sert de passerelle entre les deux couches.

  - `metier.Case` : modélise une case (coordonnées locales, valeur, état modifiable ou verrouillé).

  - `metier.Grille` : modélise un bloc 3×3 composé de 9 objets `Case` et vérifie la présence d'un chiffre dans le bloc.

  - `metier.Plateau` : stocke la matrice 3×3 de blocs (`Grille`) et la solution 9×9 ; gère la génération par backtracking, le masquage selon la difficulté, les indices et la résolution.

  - `metier.Sudoku` : moteur de règles (vérification des coups autorisés selon la difficulté, placement, effacement, échange entre cases et victoire).

  - `metier.Pile` : gère l'historique dynamique des coups (placement, effacement, échange) et l'annulation des actions.

  - `ihm.FrameJeu` : fenêtre principale de l'application gérant la navigation entre panneaux.

  - `ihm.PanelAccueil` : écran de bienvenue et lancement de partie.

  - `ihm.PanelChoixDiff` : sélection du niveau de difficulté (Facile, Moyen, Difficile).

  - `ihm.PanelJeu` : affichage de la grille 9×9, du pavé numérique, des outils, du menu d'aide et gestion des interactions joueur.

  - `ihm.PanelResultat` : écran de fin de partie affichant la victoire ou la défaite, le temps écoulé et les validations restantes.

  - `ihm.ConstantesIHM` : centralise les couleurs, bordures et marges de l'interface graphique.
````[cite: 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 44]