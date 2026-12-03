package controleur;

import ihm.FrameJeu;
import java.awt.Dimension;
import metier.Plateau;
import metier.Sudoku;

/**
 * Contrôleur principal assurant la passerelle entre l'interface graphique ({@link FrameJeu})
 * et le moteur métier ({@link Sudoku}), ainsi que l'enregistrement des coups dans la pile.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Controleur
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Instance du moteur métier gérant les règles et la grille du Sudoku */
    private Sudoku    metier;

    /** Fenêtre principale de l'interface graphique */
    private FrameJeu  frameJeu;

    /** Drapeau indiquant qu'un dépilage (Ctrl + Z) est en cours afin d'éviter le ré-empilement */
    private boolean   enCoursDAnnulation;

    /** Dimensions complètes de l'écran utilisateur */
    private Dimension tailleEcran;

    /** Hauteur de l'écran en pixels */
    int hJeu;

    /** Largeur de l'écran en pixels */
    int lJeu;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise la fenêtre principale de l'application aux dimensions de l'écran.
     */
    public Controleur()
    {
        this.frameJeu    = new FrameJeu(this);
        this.tailleEcran = java.awt.Toolkit.getDefaultToolkit().getScreenSize();

        this.hJeu = (int) this.tailleEcran.getHeight();
        this.lJeu = (int) this.tailleEcran.getWidth();

        this.frameJeu.setSize(this.tailleEcran);
    }

    /*-------------------------------*/
    /*            Getters            */
    /*-------------------------------*/

    /**
     * Retourne le niveau de difficulté de la partie courante.
     *
     * @return Niveau de difficulté (0 : Facile, 1 : Moyen, 2 : Difficile)
     */
    public int getDifficulte() { return this.metier.getDifficulte(); }

    /**
     * Retourne le plateau métier de la partie en cours.
     *
     * @return Instance de {@link Plateau}
     */
    public Plateau getPlateau() { return this.metier.getPlateau(); }

    /**
     * Retourne le chiffre inscrit dans une case donnée.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne interne (0 à 2)
     * @param col2 Indice de colonne interne (0 à 2)
     * @return Valeur de la case (0 si vide, 1 à 9 sinon)
     */
    public int getNombre(int lig, int col, int lig2, int col2)
    {
        return this.metier.getNombre(lig, col, lig2, col2);
    }

    /**
     * Retourne le nombre d'occurrences d'un chiffre actuellement placées sur la grille.
     *
     * @param nbr Chiffre recherché (1 à 9)
     * @return Nombre d'apparitions sur le plateau
     */
    public int getNbOccurrences(int nbr)
    {
        return this.metier.getPlateau().getNbOccurrences(nbr);
    }

    /*-------------------------------*/
    /*            Setters            */
    /*-------------------------------*/

    /**
     * Tente de placer un chiffre dans une case et enregistre l'ancienne valeur dans la pile d'annulation.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne interne (0 à 2)
     * @param col2 Indice de colonne interne (0 à 2)
     * @param nbr  Chiffre à placer (1 à 9)
     * @return {@code true} si le placement a réussi, {@code false} s'il est interdit
     */
    public boolean setNbrCase(int lig, int col, int lig2, int col2, int nbr)
    {
        int ancien = this.getNombre(lig, col, lig2, col2);

        // Si l'appel provient d'une annulation (Ctrl + Z), on restaure directement sans ré-empiler
        if (this.enCoursDAnnulation)
        {
            this.metier.getPlateau().setNombre(lig, col, lig2, col2, nbr);
            return true;
        }

        if (!this.metier.setNbrCase(lig, col, lig2, col2, nbr))
            return false;

        // N'enregistre le coup dans l'historique que si la valeur a effectivement changé
        int nouveau = this.getNombre(lig, col, lig2, col2);
        if (nouveau != ancien)
            this.metier.getPile().empiler("setNbrCase " + ancien + " [" + lig + "," + col + "] [" + lig2 + "," + col2 + "]");

        return true;
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Démarre une nouvelle partie métier avec le niveau de difficulté sélectionné.
     *
     * @param difficulte Niveau de difficulté (0 : Facile, 1 : Moyen, 2 : Difficile)
     */
    public void initPlateau(int difficulte)
    {
        this.metier = new Sudoku(this, difficulte);
    }

    /**
     * Génère une nouvelle grille de jeu en conservant le même niveau de difficulté.
     */
    public void resetJeu()
    {
        this.initPlateau(this.getDifficulte());
    }

    /**
     * Efface le chiffre d'une case et empile l'opération dans l'historique si elle provient du joueur.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne interne (0 à 2)
     * @param col2 Indice de colonne interne (0 à 2)
     */
    public void effacerChiffre(int lig, int col, int lig2, int col2)
    {
        int num = this.getNombre(lig, col, lig2, col2);
        this.metier.effacerChiffre(lig, col, lig2, col2);

        // Empile l'effacement uniquement hors annulation et si la case contenait réellement un chiffre
        if (!this.enCoursDAnnulation && num != 0)
            this.metier.getPile().empiler("effacerChiffre " + num + " [" + lig + "," + col + "] [" + lig2 + "," + col2 + "]");
    }

    /**
     * Échange les valeurs de deux cases et empile l'opération dans l'historique.
     *
     * @param lig1 Indice de ligne du bloc de la première case
     * @param col1 Indice de colonne du bloc de la première case
     * @param lig2 Indice de ligne interne de la première case
     * @param col2 Indice de colonne interne de la première case
     * @param lig3 Indice de ligne du bloc de la seconde case
     * @param col3 Indice de colonne du bloc de la seconde case
     * @param lig4 Indice de ligne interne de la seconde case
     * @param col4 Indice de colonne interne de la seconde case
     * @return {@code true} si l'échange est valide et effectué, {@code false} sinon
     */
    public boolean echangerNbr(int lig1, int col1, int lig2, int col2, int lig3, int col3, int lig4, int col4)
    {
        // En mode annulation, ré-inverse directement les deux cases sans recontrôle ni empilement
        if (this.enCoursDAnnulation)
        {
            int nbr1 = this.getNombre(lig1, col1, lig2, col2);
            int nbr2 = this.getNombre(lig3, col3, lig4, col4);
            this.metier.getPlateau().setNombre(lig1, col1, lig2, col2, nbr2);
            this.metier.getPlateau().setNombre(lig3, col3, lig4, col4, nbr1);
            return true;
        }

        if (!this.metier.echangerNbr(lig1, col1, lig2, col2, lig3, col3, lig4, col4))
            return false;

        this.metier.getPile().empiler("echangerNbr [" + lig1 + "," + col1 + "] [" + lig2 + "," + col2 + "] [" + lig3 + "," + col3 + "] [" + lig4 + "," + col4 + "]");
        return true;
    }

    /**
     * Annule le dernier coup joué en activant temporairement le verrou {@code enCoursDAnnulation}.
     */
    public void depilerCase()
    {
        this.enCoursDAnnulation = true;
        this.metier.getPile().depiler();
        this.enCoursDAnnulation = false;
    }

    /**
     * Vide intégralement la pile d'annulation.
     */
    public void viderPile() { this.metier.getPile().viderPile(); }

    /**
     * Indique si au moins une action peut être annulée.
     *
     * @return {@code true} si la pile n'est pas vide, {@code false} sinon
     */
    public boolean peutAnnuler() { return !this.metier.getPile().estVide(); }

    /**
     * Révèle une case valide au hasard sur le plateau.
     */
    public void donnerIndice() { this.metier.donnerIndice(); }

    /**
     * Indique si la partie est gagnée.
     *
     * @return {@code true} si la grille est résolue, {@code false} sinon
     */
    public boolean estGagne() { return this.metier.estGagne(); }

    /**
     * Indique si un chiffre a atteint ses 9 placements sur la grille.
     *
     * @param nombre Chiffre testé (1 à 9)
     * @return {@code true} si les 9 exemplaires sont posés, {@code false} sinon
     */
    public boolean estComplet(int nombre) { return this.metier.getPlateau().estComplet(nombre); }

    /**
     * Indique si une case peut être modifiée par le joueur.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne interne (0 à 2)
     * @param col2 Indice de colonne interne (0 à 2)
     * @return {@code true} si la case est jouable, {@code false} si elle est verrouillée
     */
    public boolean estCaseModifiable(int lig, int col, int lig2, int col2)
    {
        return this.metier.getPlateau().getGrille(lig, col).getCase(lig2, col2).estModifiable();
    }

    /**
     * Vérifie si le chiffre d'une case est conforme à la solution.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne interne (0 à 2)
     * @param col2 Indice de colonne interne (0 à 2)
     * @return {@code true} si la case est juste, {@code false} sinon
     */
    public boolean estCaseValide(int lig, int col, int lig2, int col2)
    {
        return this.metier.estCaseValide(lig, col, lig2, col2);
    }

    /*-------------------------------*/
    /*         Point d'entrée        */
    /*-------------------------------*/

    /**
     * Point d'entrée principal de l'application Sudoku.
     *
     * @param args Arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args)
    {
        new Controleur();
    }
}