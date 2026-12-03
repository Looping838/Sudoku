package controleur;

import ihm.FrameJeu;
import java.awt.Dimension;
import metier.Plateau;
import metier.Sudoku;

/**
 * Contrôleur principal assurant la liaison entre l'interface graphique ({@link FrameJeu})
 * et le moteur métier ({@link Sudoku}).
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Controleur
{
    /*--- Attributs ---*/
    private Sudoku    metier;
    private FrameJeu  frameJeu;
    private boolean   enCoursDAnnulation;
    private Dimension tailleEcran;
    int hJeu;
    int lJeu;

    /*--- Constructeur ---*/
    /** Initialise la fenêtre principale de l'application aux dimensions de l'écran. */
    public Controleur()
    {
        this.frameJeu    = new FrameJeu(this);
        this.tailleEcran = java.awt.Toolkit.getDefaultToolkit().getScreenSize();

        this.hJeu = (int) this.tailleEcran.getHeight();
        this.lJeu = (int) this.tailleEcran.getWidth();

        this.frameJeu.setSize(this.tailleEcran);
    }

    /*--- Getters ---*/
    /** @return Niveau de difficulté courant (0, 1 ou 2) */
    public int getDifficulte() { return this.metier.getDifficulte(); }

    /** @return Plateau métier courant */
    public Plateau getPlateau() { return this.metier.getPlateau(); }

    /**
     * Retourne le chiffre inscrit dans une case donnée.
     *
     * @param lig  Indice de ligne du bloc (0 à 2)
     * @param col  Indice de colonne du bloc (0 à 2)
     * @param lig2 Indice de ligne interne (0 à 2)
     * @param col2 Indice de colonne interne (0 à 2)
     * @return Valeur de la case (0 si vide)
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

    /*--- Setters ---*/
    /**
     * Place un chiffre dans une case et enregistre l'ancienne valeur dans la pile d'annulation.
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

        // Lors d'un Ctrl+Z, on applique directement la restauration sans ré-empiler l'action
        if (this.enCoursDAnnulation)
        {
            this.metier.getPlateau().setNombre(lig, col, lig2, col2, nbr);
            return true;
        }

        if (!this.metier.setNbrCase(lig, col, lig2, col2, nbr))
            return false;

        // Empile uniquement si la valeur de la case a réellement changé
        int nouveau = this.getNombre(lig, col, lig2, col2);
        if (nouveau != ancien)
            this.metier.getPile().empiler("setNbrCase " + ancien + " [" + lig + "," + col + "] [" + lig2 + "," + col2 + "]");

        return true;
    }

    /*--- Méthodes utilitaires ---*/
    /**
     * Démarre une nouvelle partie métier avec la difficulté choisie.
     *
     * @param difficulte Niveau de difficulté (0 : Facile, 1 : Moyen, 2 : Difficile)
     */
    public void initPlateau(int difficulte)
    {
        this.metier = new Sudoku(this, difficulte);
    }

    /** Génère une nouvelle grille de jeu en conservant le même niveau de difficulté. */
    public void resetJeu()
    {
        this.initPlateau(this.getDifficulte());
    }

    /**
     * Efface le chiffre d'une case et empile l'opération dans l'historique si nécessaire.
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

        // N'empile que si l'effacement vient du joueur (pas d'un Ctrl+Z) et que la case n'était pas vide
        if (!this.enCoursDAnnulation && num != 0)
            this.metier.getPile().empiler("effacerChiffre " + num + " [" + lig + "," + col + "] [" + lig2 + "," + col2 + "]");
    }

    /**
     * Échange les valeurs de deux cases et empile l'opération dans l'historique.
     *
     * @param lig1 Ligne bloc case 1
     * @param col1 Colonne bloc case 1
     * @param lig2 Ligne interne case 1
     * @param col2 Colonne interne case 1
     * @param lig3 Ligne bloc case 2
     * @param col3 Colonne bloc case 2
     * @param lig4 Ligne interne case 2
     * @param col4 Colonne interne case 2
     * @return {@code true} si l'échange est valide et effectué
     */
    public boolean echangerNbr(int lig1, int col1, int lig2, int col2, int lig3, int col3, int lig4, int col4)
    {
        // En mode annulation, restaure directement les deux valeurs sans recontrôle ni empilement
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

    /** Annule le dernier coup joué en verrouillant temporairement le ré-empilement. */
    public void depilerCase()
    {
        this.enCoursDAnnulation = true;
        this.metier.getPile().depiler();
        this.enCoursDAnnulation = false;
    }

    /** Vide l'historique d'annulation. */
    public void viderPile() { this.metier.getPile().viderPile(); }

    /** @return {@code true} si la pile contient au moins un coup annulable */
    public boolean peutAnnuler() { return !this.metier.getPile().estVide(); }

    /** Révèle une case valide au hasard sur le plateau. */
    public void donnerIndice() { this.metier.donnerIndice(); }

    /** @return {@code true} si la partie est gagnée */
    public boolean estGagne() { return this.metier.estGagne(); }

    /**
     * @param nombre Chiffre testé (1 à 9)
     * @return {@code true} si les 9 exemplaires du chiffre sont posés
     */
    public boolean estComplet(int nombre) { return this.metier.getPlateau().estComplet(nombre); }

    /**
     * @param lig  Indice de ligne du bloc
     * @param col  Indice de colonne du bloc
     * @param lig2 Indice de ligne interne
     * @param col2 Indice de colonne interne
     * @return {@code true} si la case peut être modifiée par le joueur
     */
    public boolean estCaseModifiable(int lig, int col, int lig2, int col2)
    {
        return this.metier.getPlateau().getGrille(lig, col).getCase(lig2, col2).estModifiable();
    }

    /**
     * @param lig  Indice de ligne du bloc
     * @param col  Indice de colonne du bloc
     * @param lig2 Indice de ligne interne
     * @param col2 Indice de colonne interne
     * @return {@code true} si le chiffre de la case correspond à la solution
     */
    public boolean estCaseValide(int lig, int col, int lig2, int col2)
    {
        return this.metier.estCaseValide(lig, col, lig2, col2);
    }

    /*--- Point d'entrée ---*/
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