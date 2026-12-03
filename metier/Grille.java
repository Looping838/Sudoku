package metier;

/**
 * Modélise un bloc 3x3 du plateau de Sudoku composé de 9 objets {@link Case}.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Grille
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Matrice bidimensionnelle 3x3 contenant les 9 cases du bloc */
    private Case[][] grille;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Instancie la matrice 3x3 et initialise ses 9 cases vides.
     */
    public Grille()
    {
        this.grille = new Case[3][3];
        this.initGrille();
    }

    /*-------------------------------*/
    /*            Getters            */
    /*-------------------------------*/

    /**
     * Retourne la matrice complète des cases composant le bloc.
     *
     * @return Tableau 3x3 de {@link Case}
     */
    public Case[][] getGrille() { return this.grille; }

    /**
     * Retourne la case située aux coordonnées locales spécifiées dans le bloc.
     *
     * @param lig Indice de ligne dans le bloc (0 à 2)
     * @param col Indice de colonne dans le bloc (0 à 2)
     * @return Instance de {@link Case} correspondante
     */
    public Case getCase(int lig, int col) { return this.grille[lig][col]; }

    /*-------------------------------*/
    /*            Setters            */
    /*-------------------------------*/

    /**
     * Inscrit un chiffre dans la case désignée du bloc.
     *
     * @param lig Indice de ligne dans le bloc (0 à 2)
     * @param col Indice de colonne dans le bloc (0 à 2)
     * @param nbr Chiffre à placer (0 à 9)
     */
    public void setCase(int lig, int col, int nbr)
    {
        this.grille[lig][col].setNombre(nbr);
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Instancie chacune des 9 cases vides du bloc 3x3 avec ses coordonnées locales.
     */
    public void initGrille()
    {
        // Double boucle parcourant les 3 lignes et 3 colonnes pour créer chaque cellule
        for (int ligne = 0; ligne < this.grille.length; ligne++)
        {
            for (int colonne = 0; colonne < this.grille[ligne].length; colonne++)
            {
                this.grille[ligne][colonne] = new Case(ligne, colonne);
            }
        }
    }

    /**
     * Vérifie si un chiffre est déjà présent dans ce bloc 3x3 (règle d'unicité par région).
     *
     * @param nombre Chiffre recherché (1 à 9)
     * @return {@code true} si le chiffre est déjà présent dans le bloc, {@code false} sinon
     */
    public boolean estPresent(int nombre)
    {
        // Parcours séquentiel des 9 cases du bloc pour détecter un éventuel doublon
        for (int ligne = 0; ligne < this.grille.length; ligne++)
        {
            for (int colonne = 0; colonne < this.grille[ligne].length; colonne++)
            {
                if (this.grille[ligne][colonne].getNombre() == nombre)
                    return true;
            }
        }
        return false;
    }
}