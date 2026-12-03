package metier;

import controleur.Controleur;

/**
 * Moteur métier principal du Sudoku gérant les règles de placement, les échanges, les indices et la victoire.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Sudoku
{
    /*--- Attributs ---*/
    private Plateau plateau;
    private int     difficulte;
    private Pile    pile;

    /*--- Constructeur ---*/
    /**
     * Initialise une partie de Sudoku avec la difficulté spécifiée et sa pile d'historique.
     *
     * @param ctrl       Référence vers le contrôleur de l'application
     * @param difficulte Niveau de difficulté (0 : Facile, 1 : Moyen, 2 : Difficile)
     */
    public Sudoku(Controleur ctrl, int difficulte)
    {
        this.plateau    = new Plateau();
        this.difficulte = difficulte;
        this.setPlateauJeu();
        this.pile       = new Pile(ctrl);
    }

    /*--- Getters ---*/
    /** @return Niveau de difficulté de la partie (0, 1 ou 2) */
    public int getDifficulte() { return this.difficulte; }

    /** @return Plateau de jeu 9x9 */
    public Plateau getPlateau() { return this.plateau; }

    /** @return Pile d'historique des coups */
    public Pile getPile() { return this.pile; }

    /**
     * Retourne la valeur contenue dans une case donnée.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     * @return Chiffre de la case (0 si vide)
     */
    public int getNombre(int lig, int col, int lig2, int col2)
    {
        return this.plateau.getGrille(lig, col).getCase(lig2, col2).getNombre();
    }

    /*--- Setters ---*/
    /** Génère une nouvelle grille selon la difficulté courante. */
    public void setPlateauJeu()
    {
        this.plateau.setPlateauJeu(this.difficulte);
    }

    /**
     * Tente de placer un chiffre dans une case en appliquant le blocage préventif en Facile et Moyen.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     * @param nbr  Chiffre à placer (1 à 9)
     * @return {@code true} si le placement est autorisé et effectué, {@code false} sinon
     */
    public boolean setNbrCase(int lig, int col, int lig2, int col2, int nbr)
    {
        if (!this.estCoupAutorise(lig, col, lig2, col2, nbr))
            return false;

        this.plateau.setNombre(lig, col, lig2, col2, nbr);
        return true;
    }

    /*--- Méthodes utilitaires ---*/
    /**
     * Vérifie si un placement est autorisé selon la difficulté :
     * en Facile (0) et Moyen (1), tout doublon sur la ligne, colonne ou bloc est bloqué préventivement.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     * @param nbr  Chiffre candidat (0 à 9)
     * @return {@code true} si le coup est autorisé, {@code false} en cas de conflit
     */
    public boolean estCoupAutorise(int lig, int col, int lig2, int col2, int nbr)
    {
        // En mode Difficile (2) ou lors d'un effacement (0), on autorise toujours la saisie libre
        if (nbr == 0 || this.difficulte == 2)
            return true;

        // Vide temporairement la case cible pour éviter qu'elle n'entre en conflit avec sa propre valeur
        int ancien = this.getNombre(lig, col, lig2, col2);
        this.plateau.setNombre(lig, col, lig2, col2, 0);

        boolean conflit = this.plateau.estPresent(lig, col, lig2, col2, nbr)
                       || this.plateau.getGrille(lig, col).estPresent(nbr);

        this.plateau.setNombre(lig, col, lig2, col2, ancien);
        return !conflit;
    }

    /**
     * Efface le contenu d'une case en la remettant à 0.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     */
    public void effacerChiffre(int lig, int col, int lig2, int col2)
    {
        this.plateau.getGrille(lig, col).getCase(lig2, col2).setNombre(0);
    }

    /**
     * Échange les valeurs de deux cases si les règles de la difficulté l'autorisent.
     *
     * @param lig1 Ligne bloc case 1
     * @param col1 Colonne bloc case 1
     * @param lig2 Ligne interne case 1
     * @param col2 Colonne interne case 1
     * @param lig3 Ligne bloc case 2
     * @param col3 Colonne bloc case 2
     * @param lig4 Ligne interne case 2
     * @param col4 Colonne interne case 2
     * @return {@code true} si l'échange est valide et effectué, {@code false} sinon
     */
    public boolean echangerNbr(int lig1, int col1, int lig2, int col2, int lig3, int col3, int lig4, int col4)
    {
        int nbr1 = this.getNombre(lig1, col1, lig2, col2);
        int nbr2 = this.getNombre(lig3, col3, lig4, col4);

        // En mode Facile ou Moyen, vérifie que l'échange ne crée aucun doublon sur les deux positions
        if (this.difficulte == 0 || this.difficulte == 1)
        {
            this.plateau.setNombre(lig1, col1, lig2, col2, 0);
            this.plateau.setNombre(lig3, col3, lig4, col4, 0);

            boolean ok1 = this.estCoupAutorise(lig1, col1, lig2, col2, nbr2);
            boolean ok2 = this.estCoupAutorise(lig3, col3, lig4, col4, nbr1);

            this.plateau.setNombre(lig1, col1, lig2, col2, nbr1);
            this.plateau.setNombre(lig3, col3, lig4, col4, nbr2);

            if (!ok1 || !ok2)
                return false;
        }

        this.plateau.getGrille(lig1, col1).getCase(lig2, col2).setNombre(nbr2);
        this.plateau.getGrille(lig3, col3).getCase(lig4, col4).setNombre(nbr1);
        return true;
    }

    /** Déclenche la révélation d'un indice aléatoire sur le plateau. */
    public void donnerIndice()
    {
        this.plateau.donnerIndice();
    }

    /**
     * Vérifie si la valeur d'une case est conforme à la solution.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     * @return {@code true} si la case est valide
     */
    public boolean estCaseValide(int lig, int col, int lig2, int col2)
    {
        return this.plateau.estCaseValide(lig, col, lig2, col2);
    }

    /** @return {@code true} si l'ensemble de la grille correspond à la solution */
    public boolean estGagne()
    {
        return this.plateau.estResolu();
    }
}