package metier;

import controleur.Controleur;

/**
 * Moteur métier principal du Sudoku orchestrant le plateau, les règles de placement
 * selon la difficulté, les échanges entre cases, les indices et la détection de victoire.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Sudoku
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Plateau de jeu 9x9 structuré en blocs */
    private Plateau plateau;

    /** Niveau de difficulté de la partie (0 : Facile, 1 : Moyen, 2 : Difficile) */
    private int     difficulte;

    /** Pile d'historique mémorisant les coups joués pour l'annulation */
    private Pile    pile;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise une nouvelle partie de Sudoku avec la difficulté choisie.
     *
     * @param ctrl       Référence vers le contrôleur de l'application
     * @param difficulte Niveau de difficulté (0, 1 ou 2)
     */
    public Sudoku(Controleur ctrl, int difficulte)
    {
        this.plateau    = new Plateau();
        this.difficulte = difficulte;
        this.setPlateauJeu();
        this.pile       = new Pile(ctrl);
    }

    /*-------------------------------*/
    /*            Getters            */
    /*-------------------------------*/

    /**
     * Retourne le niveau de difficulté de la partie en cours.
     *
     * @return Entier représentant la difficulté (0, 1 ou 2)
     */
    public int getDifficulte() { return this.difficulte; }

    /**
     * Retourne l'instance du {@link Plateau} associée à la partie.
     *
     * @return Plateau de jeu
     */
    public Plateau getPlateau() { return this.plateau; }

    /**
     * Retourne la pile d'historique des actions du joueur.
     *
     * @return Instance de {@link Pile}
     */
    public Pile getPile() { return this.pile; }

    /**
     * Retourne le chiffre inscrit dans une case donnée.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     * @return Valeur de la case (0 si vide, 1 à 9 sinon)
     */
    public int getNombre(int lig, int col, int lig2, int col2)
    {
        return this.plateau.getGrille(lig, col).getCase(lig2, col2).getNombre();
    }

    /*-------------------------------*/
    /*            Setters            */
    /*-------------------------------*/

    /**
     * Génère et initialise la grille de jeu selon la difficulté courante.
     */
    public void setPlateauJeu()
    {
        this.plateau.setPlateauJeu(this.difficulte);
    }

    /**
     * Tente de placer un chiffre dans une case en respectant les règles de la difficulté.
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

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Vérifie si un chiffre peut être posé sur une case sans conflit :
     * en Facile (0) et Moyen (1), tout doublon sur la ligne, colonne ou bloc est bloqué préventivement.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne dans le bloc (0 à 2)
     * @param col2 Indice de colonne dans le bloc (0 à 2)
     * @param nbr  Chiffre candidat (0 à 9)
     * @return {@code true} si le coup est autorisé, {@code false} en cas de doublon préventif
     */
    public boolean estCoupAutorise(int lig, int col, int lig2, int col2, int nbr)
    {
        // En mode Difficile (2) ou lors d'un effacement (0), aucun blocage préventif n'est appliqué
        if (nbr == 0 || this.difficulte == 2)
            return true;

        // Vide temporairement la case cible pour éviter qu'elle ne déclenche un faux conflit avec elle-même
        int ancien = this.getNombre(lig, col, lig2, col2);
        this.plateau.setNombre(lig, col, lig2, col2, 0);

        boolean conflit = this.plateau.estPresent(lig, col, lig2, col2, nbr)
                       || this.plateau.getGrille(lig, col).estPresent(nbr);

        // Restaure la valeur initiale avant de retourner le résultat du contrôle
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
     * Échange les valeurs de deux cases si les règles de difficulté l'autorisent.
     *
     * @param lig1 Ligne du bloc de la première case
     * @param col1 Colonne du bloc de la première case
     * @param lig2 Ligne interne de la première case
     * @param col2 Colonne interne de la première case
     * @param lig3 Ligne du bloc de la seconde case
     * @param col3 Colonne du bloc de la seconde case
     * @param lig4 Ligne interne de la seconde case
     * @param col4 Colonne interne de la seconde case
     * @return {@code true} si l'échange est valide et effectué, {@code false} sinon
     */
    public boolean echangerNbr(int lig1, int col1, int lig2, int col2, int lig3, int col3, int lig4, int col4)
    {
        int nbr1 = this.getNombre(lig1, col1, lig2, col2);
        int nbr2 = this.getNombre(lig3, col3, lig4, col4);

        // En mode Facile ou Moyen, simule le retrait des deux chiffres pour vérifier que l'inversion est légale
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

    /**
     * Déclenche la révélation d'un indice aléatoire sur le plateau.
     */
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
     * @return {@code true} si la case est juste, {@code false} sinon
     */
    public boolean estCaseValide(int lig, int col, int lig2, int col2)
    {
        return this.plateau.estCaseValide(lig, col, lig2, col2);
    }

    /**
     * Indique si l'ensemble des 81 cases correspond à la solution.
     *
     * @return {@code true} si la partie est gagnée, {@code false} sinon
     */
    public boolean estGagne()
    {
        return this.plateau.estResolu();
    }
}