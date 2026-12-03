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
    /*--- Attributs ---*/
    private Case[][] grille;

    /*--- Constructeur ---*/
    /** Instancie la matrice 3x3 et initialise ses 9 cases vides. */
    public Grille()
    {
        this.grille = new Case[3][3];
        this.initGrille();
    }

    /*--- Getters ---*/
    /** @return Matrice 3x3 des cases composant le bloc */
    public Case[][] getGrille() { return this.grille; }

    /**
     * Retourne la case située aux coordonnées locales spécifiées.
     *
     * @param lig Indice de ligne dans le bloc (0 à 2)
     * @param col Indice de colonne dans le bloc (0 à 2)
     * @return Instance de {@link Case} correspondante
     */
    public Case getCase(int lig, int col) { return this.grille[lig][col]; }

    /*--- Setters ---*/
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

    /*--- Méthodes utilitaires ---*/
    /** Instancie chacune des 9 cases vides du bloc 3x3. */
    public void initGrille()
    {
        // Parcours des 3 lignes et 3 colonnes du bloc pour créer chaque objet Case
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
        // Recherche séquentielle dans les 9 cases du bloc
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