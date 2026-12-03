package metier;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente le plateau complet 9x9 du Sudoku structuré en une matrice 3x3 de blocs ({@link Grille}),
 * ainsi que la solution complète générée en début de partie.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Plateau
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Matrice 3x3 des blocs constituant la grille de jeu */
    private Grille[][] plateau;

    /** Matrice 9x9 mémorisant la grille complète valide pour la vérification et les indices */
    private int[][]    solution;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise la matrice 3x3 de blocs et le tableau 9x9 de solution.
     */
    public Plateau()
    {
        this.plateau  = new Grille[3][3];
        this.solution = new int[9][9];
        this.initPlateau();
    }

    /*-------------------------------*/
    /*            Getters            */
    /*-------------------------------*/

    /**
     * Retourne la matrice 3x3 des blocs du plateau.
     *
     * @return Tableau bidimensionnel de {@link Grille}
     */
    public Grille[][] getPlateau() { return this.plateau; }

    /**
     * Retourne le bloc 3x3 situé aux coordonnées de bloc spécifiées.
     *
     * @param lig Indice de ligne du bloc (0 à 2)
     * @param col Indice de colonne du bloc (0 à 2)
     * @return Bloc {@link Grille} correspondant
     */
    public Grille getGrille(int lig, int col) { return this.plateau[lig][col]; }

    /**
     * Retourne le chiffre attendu dans la solution aux coordonnées globales données.
     *
     * @param ligGlob Indice de ligne globale (0 à 8)
     * @param colGlob Indice de colonne globale (0 à 8)
     * @return Chiffre solution (1 à 9)
     */
    public int getSolution(int ligGlob, int colGlob) { return this.solution[ligGlob][colGlob]; }

    /**
     * Compte le nombre total d'exemplaires d'un chiffre actuellement présents sur les 81 cases.
     *
     * @param nombre Chiffre recherché (1 à 9)
     * @return Nombre d'apparitions sur la grille
     */
    public int getNbOccurrences(int nombre)
    {
        int cpt = 0;

        // Parcours exhaustif des 9 blocs et des 9 cases de chaque bloc
        for (int lig = 0; lig < 3; lig++)
            for (int col = 0; col < 3; col++)
                for (int l = 0; l < 3; l++)
                    for (int c = 0; c < 3; c++)
                        if (this.plateau[lig][col].getCase(l, c).getNombre() == nombre)
                            cpt++;

        return cpt;
    }

    /*-------------------------------*/
    /*            Setters            */
    /*-------------------------------*/

    /**
     * Inscrit un chiffre valide (0 à 9) dans la case désignée par ses coordonnées 4D.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     * @param nbr  Chiffre à placer (0 pour vider, 1 à 9 sinon)
     */
    public void setNombre(int lig, int col, int lig2, int col2, int nbr)
    {
        // Filtre toute valeur invalide hors de [0..9]
        if (nbr < 0 || nbr > 9)
            return;

        this.plateau[lig][col].setCase(lig2, col2, nbr);
    }

    /**
     * Génère une grille complète valide, sauvegarde sa solution puis masque
     * un nombre de cases dépendant du niveau de difficulté choisi.
     *
     * @param difficulte Niveau de difficulté (0 : Facile, 1 : Moyen, 2 : Difficile)
     */
    public void setPlateauJeu(int difficulte)
    {
        this.initPlateau();
        this.remplirGrille(0);

        // 1. Sauvegarde intégrale de la grille résolue dans la matrice solution 9x9
        for (int ligGlob = 0; ligGlob < 9; ligGlob++)
        {
            for (int colGlob = 0; colGlob < 9; colGlob++)
            {
                this.solution[ligGlob][colGlob] = this.plateau[ligGlob / 3][colGlob / 3]
                                                       .getCase(ligGlob % 3, colGlob % 3)
                                                       .getNombre();
            }
        }

        // 2. Définition du nombre de cases à masquer selon la difficulté (40 Facile, 50 Moyen, 58 Difficile)
        int nbCasesASupprimer = 40;
        if (difficulte == 1)
            nbCasesASupprimer = 50;
        else if (difficulte == 2)
            nbCasesASupprimer = 58;

        // 3. Suppression aléatoire de cases distinctes jusqu'à atteindre le quota prévu
        int supprimees = 0;
        while (supprimees < nbCasesASupprimer)
        {
            int ligGlob = (int) (Math.random() * 9);
            int colGlob = (int) (Math.random() * 9);

            int ligBloc = ligGlob / 3;
            int colBloc = colGlob / 3;
            int ligCase = ligGlob % 3;
            int colCase = colGlob % 3;

            // On ne décrémente le quota que si la case tirée au sort n'était pas déjà vide
            if (!this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).estVide())
            {
                this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).setNombre(0);
                supprimees++;
            }
        }

        // 4. Verrouillage des cases restées visibles afin qu'elles soient non modifiables
        for (int lig = 0; lig < 3; lig++)
            for (int col = 0; col < 3; col++)
                for (int l = 0; l < 3; l++)
                    for (int c = 0; c < 3; c++)
                        if (!this.plateau[lig][col].getCase(l, c).estVide())
                            this.plateau[lig][col].getCase(l, c).setEstModifiable(false);
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Instancie les 9 blocs 3x3 vides composant le plateau.
     */
    public void initPlateau()
    {
        for (int ligne = 0; ligne < this.plateau.length; ligne++)
            for (int colonne = 0; colonne < this.plateau[ligne].length; colonne++)
                this.plateau[ligne][colonne] = new Grille();
    }

    /**
     * Vérifie si un chiffre apparaît déjà sur la même ligne globale ou la même colonne globale
     * que la case ciblée.
     *
     * @param lig    Indice de ligne du bloc (0 à 2)
     * @param col    Indice de colonne du bloc (0 à 2)
     * @param lig2   Indice de ligne dans le bloc (0 à 2)
     * @param col2   Indice de colonne dans le bloc (0 à 2)
     * @param nombre Chiffre recherché (1 à 9)
     * @return {@code true} en cas de doublon sur la ligne ou la colonne, {@code false} sinon
     */
    public boolean estPresent(int lig, int col, int lig2, int col2, int nombre)
    {
        // Conversion des coordonnées 4D (bloc + case) en coordonnées globales [0..8]
        int ligneGlobale = lig * 3 + lig2;
        int colGlobale   = col * 3 + col2;

        for (int ligne = 0; ligne < this.plateau.length; ligne++)
        {
            for (int colonne = 0; colonne < this.plateau[ligne].length; colonne++)
            {
                for (int l = 0; l < 3; l++)
                {
                    for (int c = 0; c < 3; c++)
                    {
                        // Filtre uniquement les cases situées sur la même ligne ou colonne globale
                        if (ligne * 3 + l == ligneGlobale || colonne * 3 + c == colGlobale)
                            if (this.plateau[ligne][colonne].getCase(l, c).getNombre() == nombre)
                                return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Vérifie si le chiffre d'une case correspond exactement à la valeur attendue dans la solution.
     *
     * @param ligBloc Indice de ligne du bloc (0 à 2)
     * @param colBloc Indice de colonne du bloc (0 à 2)
     * @param ligCase Indice de ligne dans le bloc (0 à 2)
     * @param colCase Indice de colonne dans le bloc (0 à 2)
     * @return {@code true} si la case est valide, {@code false} sinon
     */
    public boolean estCaseValide(int ligBloc, int colBloc, int ligCase, int colCase)
    {
        return this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).getNombre()
            == this.solution[ligBloc * 3 + ligCase][colBloc * 3 + colCase];
    }

    /**
     * Indique si un chiffre a été placé 9 fois sur le plateau.
     *
     * @param nombre Chiffre testé (1 à 9)
     * @return {@code true} si les 9 exemplaires sont placés, {@code false} sinon
     */
    public boolean estComplet(int nombre)
    {
        return this.getNbOccurrences(nombre) >= 9;
    }

    /**
     * Vérifie si l'ensemble des 81 cases du plateau correspond à la solution.
     *
     * @return {@code true} si la grille est entièrement résolue, {@code false} sinon
     */
    public boolean estResolu()
    {
        // Dès qu'une seule case diffère de la solution, la partie n'est pas encore gagnée
        for (int lig = 0; lig < 3; lig++)
            for (int col = 0; col < 3; col++)
                for (int l = 0; l < 3; l++)
                    for (int c = 0; c < 3; c++)
                        if (!this.estCaseValide(lig, col, l, c))
                            return false;

        return true;
    }

    /**
     * Révèle la bonne valeur sur une case modifiable non encore résolue choisie au hasard,
     * puis la verrouille définitivement.
     */
    public void donnerIndice()
    {
        List<int[]> lstIndices = new ArrayList<>();

        // Recense toutes les cases jouables qui sont vides ou contiennent une erreur
        for (int lig1 = 0; lig1 < 3; lig1++)
        {
            for (int col1 = 0; col1 < 3; col1++)
            {
                for (int lig2 = 0; lig2 < 3; lig2++)
                {
                    for (int col2 = 0; col2 < 3; col2++)
                    {
                        if (this.plateau[lig1][col1].getCase(lig2, col2).estModifiable()
                            && this.plateau[lig1][col1].getCase(lig2, col2).getNombre() != this.solution[lig1 * 3 + lig2][col1 * 3 + col2])
                        {
                            lstIndices.add(new int[]{lig1, col1, lig2, col2});
                        }
                    }
                }
            }
        }

        // Tire au sort l'une des cases éligibles, inscrit sa solution et la verrouille
        if (!lstIndices.isEmpty())
        {
            int[] indice = lstIndices.get((int) (Math.random() * lstIndices.size()));
            int lig1 = indice[0], col1 = indice[1], lig2 = indice[2], col2 = indice[3];

            this.plateau[lig1][col1].getCase(lig2, col2).setNombre(this.solution[lig1 * 3 + lig2][col1 * 3 + col2]);
            this.plateau[lig1][col1].getCase(lig2, col2).setEstModifiable(false);
        }
    }

    /**
     * Génère un tableau contenant les chiffres de 1 à 9 mélangés aléatoirement
     * selon l'algorithme de Fisher-Yates.
     *
     * @return Tableau d'entiers de 1 à 9 mélangé
     */
    private int[] melangerChiffres()
    {
        int[] chiffres = {1, 2, 3, 4, 5, 6, 7, 8, 9};

        // Mélange en place garantissant une équiprobabilité de toutes les permutations
        for (int i = chiffres.length - 1; i > 0; i--)
        {
            int j       = (int) (Math.random() * (i + 1));
            int tmp     = chiffres[i];
            chiffres[i] = chiffres[j];
            chiffres[j] = tmp;
        }
        return chiffres;
    }

    /**
     * Remplit récursivement les 81 cases de la grille par backtracking (retour sur trace).
     *
     * @param indexCase Position linéaire courante dans la grille (de 0 à 81)
     * @return {@code true} si une grille complète valide a été construite, {@code false} s'il faut revenir en arrière
     */
    private boolean remplirGrille(int indexCase)
    {
        // Condition d'arrêt : les 81 cases (indices 0 à 80) ont toutes reçu un chiffre valide
        if (indexCase == 81)
            return true;

        // Conversion de l'index linéaire [0..80] en coordonnées globales puis locales (bloc/case)
        int ligGlob = indexCase / 9;
        int colGlob = indexCase % 9;
        int ligBloc = ligGlob / 3;
        int colBloc = colGlob / 3;
        int ligCase = ligGlob % 3;
        int colCase = colGlob % 3;

        int[] chiffres = this.melangerChiffres();

        for (int i = 0; i < chiffres.length; i++)
        {
            int nbr = chiffres[i];

            // Vérifie l'absence de conflit sur la ligne, la colonne et le bloc 3x3
            if (!this.estPresent(ligBloc, colBloc, ligCase, colCase, nbr)
                && !this.plateau[ligBloc][colBloc].estPresent(nbr))
            {
                this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).setNombre(nbr);

                // Poursuit le remplissage sur la case suivante
                if (this.remplirGrille(indexCase + 1))
                    return true;

                // Impasse rencontrée plus loin : on annule ce choix (backtrack) avant d'essayer un autre chiffre
                this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).setNombre(0);
            }
        }
        return false;
    }
}