package metier;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente le plateau 9x9 du Sudoku structuré en 3x3 blocs ({@link Grille}), ainsi que sa solution complète.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Plateau
{
    /*--- Attributs ---*/
    private Grille[][] plateau;
    private int[][]    solution;

    /*--- Constructeur ---*/
    /** Initialise la matrice 3x3 de blocs et le tableau 9x9 mémorisant la solution. */
    public Plateau()
    {
        this.plateau  = new Grille[3][3];
        this.solution = new int[9][9];
        this.initPlateau();
    }

    /*--- Getters ---*/
    /** @return Matrice 3x3 des blocs {@link Grille} */
    public Grille[][] getPlateau() { return this.plateau; }

    /**
     * Retourne le bloc 3x3 situé aux indices de bloc donnés.
     *
     * @param lig Indice de ligne du bloc (0 à 2)
     * @param col Indice de colonne du bloc (0 à 2)
     * @return Bloc {@link Grille} correspondant
     */
    public Grille getGrille(int lig, int col) { return this.plateau[lig][col]; }

    /**
     * Retourne le chiffre attendu dans la solution aux coordonnées globales (0 à 8).
     *
     * @param ligGlob Indice de ligne globale (0 à 8)
     * @param colGlob Indice de colonne globale (0 à 8)
     * @return Chiffre solution (1 à 9)
     */
    public int getSolution(int ligGlob, int colGlob) { return this.solution[ligGlob][colGlob]; }

    /**
     * Compte le nombre total d'exemplaires d'un chiffre actuellement placés sur les 81 cases.
     *
     * @param nombre Chiffre recherché (1 à 9)
     * @return Nombre d'occurrences sur le plateau
     */
    public int getNbOccurrences(int nombre)
    {
        int cpt = 0;
        // Parcours des 9 blocs puis des 9 cases de chaque bloc
        for (int lig = 0; lig < 3; lig++)
            for (int col = 0; col < 3; col++)
                for (int l = 0; l < 3; l++)
                    for (int c = 0; c < 3; c++)
                        if (this.plateau[lig][col].getCase(l, c).getNombre() == nombre)
                            cpt++;
        return cpt;
    }

    /*--- Setters ---*/
    /**
     * Inscrit un chiffre valide (0 à 9) dans la case désignée par ses coordonnées 4D.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     * @param nbr  Chiffre à inscrire (0 pour vider, 1 à 9 sinon)
     */
    public void setNombre(int lig, int col, int lig2, int col2, int nbr)
    {
        // Ignore toute valeur hors de l'intervalle autorisé [0..9]
        if (nbr < 0 || nbr > 9)
            return;

        this.plateau[lig][col].setCase(lig2, col2, nbr);
    }

    /**
     * Génère une grille complète valide, sauvegarde sa solution puis masque un nombre de cases
     * dépendant de la difficulté choisie.
     *
     * @param difficulte Niveau de difficulté (0 : Facile, 1 : Moyen, 2 : Difficile)
     */
    public void setPlateauJeu(int difficulte)
    {
        this.initPlateau();
        this.remplirGrille(0);

        // 1. Copie de la grille complète résolue dans la matrice solution 9x9
        for (int ligGlob = 0; ligGlob < 9; ligGlob++)
        {
            for (int colGlob = 0; colGlob < 9; colGlob++)
            {
                this.solution[ligGlob][colGlob] = this.plateau[ligGlob / 3][colGlob / 3]
                                                       .getCase(ligGlob % 3, colGlob % 3)
                                                       .getNombre();
            }
        }

        // 2. Détermination du nombre de trous selon le niveau (40 Facile, 50 Moyen, 58 Difficile)
        int nbCasesASupprimer = 40;
        if (difficulte == 1)
            nbCasesASupprimer = 50;
        else if (difficulte == 2)
            nbCasesASupprimer = 58;

        // 3. Suppression aléatoire des cases jouables tant que le quota n'est pas atteint
        int supprimees = 0;
        while (supprimees < nbCasesASupprimer)
        {
            int ligGlob = (int) (Math.random() * 9);
            int colGlob = (int) (Math.random() * 9);

            int ligBloc = ligGlob / 3;
            int colBloc = colGlob / 3;
            int ligCase = ligGlob % 3;
            int colCase = colGlob % 3;

            // Vérifie que la case tirée au sort n'a pas déjà été vidée
            if (!this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).estVide())
            {
                this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).setNombre(0);
                supprimees++;
            }
        }

        // 4. Verrouillage des cases restantes pour qu'elles soient non modifiables par le joueur
        for (int lig = 0; lig < 3; lig++)
            for (int col = 0; col < 3; col++)
                for (int l = 0; l < 3; l++)
                    for (int c = 0; c < 3; c++)
                        if (!this.plateau[lig][col].getCase(l, c).estVide())
                            this.plateau[lig][col].getCase(l, c).setEstModifiable(false);
    }

    /*--- Méthodes utilitaires ---*/
    /** Instancie les 9 blocs 3x3 vides composant le plateau. */
    public void initPlateau()
    {
        for (int ligne = 0; ligne < this.plateau.length; ligne++)
            for (int colonne = 0; colonne < this.plateau[ligne].length; colonne++)
                this.plateau[ligne][colonne] = new Grille();
    }

    /**
     * Vérifie si un chiffre est déjà présent sur la même ligne globale ou la même colonne globale.
     *
     * @param lig    Indice de ligne du bloc (0 à 2)
     * @param col    Indice de colonne du bloc (0 à 2)
     * @param lig2   Indice de ligne dans le bloc (0 à 2)
     * @param col2   Indice de colonne dans le bloc (0 à 2)
     * @param nombre Chiffre recherché (1 à 9)
     * @return {@code true} si un doublon existe sur la ligne ou la colonne, {@code false} sinon
     */
    public boolean estPresent(int lig, int col, int lig2, int col2, int nombre)
    {
        // Conversion des coordonnées locales (bloc + case) en coordonnées globales [0..8]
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
                        // Ne teste que les cases appartenant à la même ligne ou colonne globale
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
     * Vérifie si le chiffre d'une case correspond exactement à celui de la solution.
     *
     * @param ligBloc Indice de ligne du bloc (0 à 2)
     * @param colBloc Indice de colonne du bloc (0 à 2)
     * @param ligCase Indice de ligne dans le bloc (0 à 2)
     * @param colCase Indice de colonne dans le bloc (0 à 2)
     * @return {@code true} si la case est juste, {@code false} sinon
     */
    public boolean estCaseValide(int ligBloc, int colBloc, int ligCase, int colCase)
    {
        return this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).getNombre()
            == this.solution[ligBloc * 3 + ligCase][colBloc * 3 + colCase];
    }

    /**
     * Indique si un chiffre a atteint ses 9 placements sur la grille.
     *
     * @param nombre Chiffre testé (1 à 9)
     * @return {@code true} si les 9 exemplaires sont posés
     */
    public boolean estComplet(int nombre)
    {
        return this.getNbOccurrences(nombre) >= 9;
    }

    /**
     * Vérifie si l'intégralité des 81 cases correspond à la solution.
     *
     * @return {@code true} si la grille est entièrement résolue, {@code false} sinon
     */
    public boolean estResolu()
    {
        // Dès qu'une seule case diffère de la solution, la grille n'est pas résolue
        for (int lig = 0; lig < 3; lig++)
            for (int col = 0; col < 3; col++)
                for (int l = 0; l < 3; l++)
                    for (int c = 0; c < 3; c++)
                        if (!this.estCaseValide(lig, col, l, c))
                            return false;
        return true;
    }

    /** Révèle la bonne valeur sur une case modifiable non résolue choisie au hasard et la verrouille. */
    public void donnerIndice()
    {
        List<int[]> lstIndices = new ArrayList<>();

        // Collecte toutes les cases modifiables dont la valeur actuelle n'est pas encore la bonne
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

        // Si au moins une case éligible existe, on en choisit une au hasard et on la verrouille
        if (!lstIndices.isEmpty())
        {
            int[] indice = lstIndices.get((int) (Math.random() * lstIndices.size()));
            int lig1 = indice[0], col1 = indice[1], lig2 = indice[2], col2 = indice[3];

            this.plateau[lig1][col1].getCase(lig2, col2).setNombre(this.solution[lig1 * 3 + lig2][col1 * 3 + col2]);
            this.plateau[lig1][col1].getCase(lig2, col2).setEstModifiable(false);
        }
    }

    /**
     * Retourne un tableau contenant les chiffres de 1 à 9 mélangés selon l'algorithme de Fisher-Yates.
     *
     * @return Tableau d'entiers de 1 à 9 dans un ordre aléatoire
     */
    private int[] melangerChiffres()
    {
        int[] chiffres = {1, 2, 3, 4, 5, 6, 7, 8, 9};

        // Mélange en place de Fisher-Yates pour garantir une génération de grille imprévisible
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
     * Remplit récursivement les 81 cases de la grille par backtracking.
     *
     * @param indexCase Position linéaire courante (0 à 81)
     * @return {@code true} si la grille est complète et valide, {@code false} s'il faut revenir en arrière
     */
    private boolean remplirGrille(int indexCase)
    {
        // Condition d'arrêt : les 81 cases (indices 0 à 80) ont été remplies avec succès
        if (indexCase == 81)
            return true;

        // Conversion de l'index linéaire [0..80] en coordonnées globales puis coordonnées de bloc/case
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

            // Teste si le chiffre respecte simultanément la ligne, la colonne et le bloc 3x3
            if (!this.estPresent(ligBloc, colBloc, ligCase, colCase, nbr)
                && !this.plateau[ligBloc][colBloc].estPresent(nbr))
            {
                this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).setNombre(nbr);

                // Appel récursif sur la case suivante
                if (this.remplirGrille(indexCase + 1))
                    return true;

                // Impasse : réinitialisation de la case (backtrack) avant de tester le chiffre suivant
                this.plateau[ligBloc][colBloc].getCase(ligCase, colCase).setNombre(0);
            }
        }
        return false;
    }
}