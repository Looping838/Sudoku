package metier;

/**
 * Représente une case individuelle d'un bloc 3x3 de Sudoku.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Case
{
    /*--- Attributs ---*/
    private int     x;
    private int     y;
    private int     nombre;
    private boolean estModifiable;

    /*--- Constructeur ---*/
    /**
     * Initialise une case vide (valeur 0) et modifiable aux coordonnées locales données.
     *
     * @param x Indice de ligne dans le bloc (0 à 2)
     * @param y Indice de colonne dans le bloc (0 à 2)
     */
    public Case(int x, int y)
    {
        this.x             = x;
        this.y             = y;
        this.nombre        = 0;
        this.estModifiable = true;
    }

    /*--- Getters ---*/
    /** @return Indice de ligne de la case dans son bloc (0 à 2) */
    public int getX() { return this.x; }

    /** @return Indice de colonne de la case dans son bloc (0 à 2) */
    public int getY() { return this.y; }

    /** @return Valeur actuelle de la case (1 à 9, ou 0 si vide) */
    public int getNombre() { return this.nombre; }

    /** @return {@code true} si la case ne contient aucun chiffre (valeur 0) */
    public boolean estVide() { return this.nombre == 0; }

    /** @return {@code true} si le joueur peut modifier cette case, {@code false} si elle est verrouillée */
    public boolean estModifiable() { return this.estModifiable; }

    /*--- Setters ---*/
    /** @param x Nouvel indice de ligne dans le bloc */
    public void setX(int x) { this.x = x; }

    /** @param y Nouvel indice de colonne dans le bloc */
    public void setY(int y) { this.y = y; }

    /**
     * Affecte un chiffre à la case uniquement si elle n'est pas verrouillée (indice initial ou révélé).
     *
     * @param nombre Chiffre à inscrire (0 à 9)
     */
    public void setNombre(int nombre)
    {
        // Protection : empêche d'écraser une valeur fixe ou un indice révélé
        if (this.estModifiable)
            this.nombre = nombre;
    }

    /** @param bool {@code true} pour autoriser la modification, {@code false} pour verrouiller la case */
    public void setEstModifiable(boolean bool) { this.estModifiable = bool; }
}