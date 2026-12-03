package metier;

/**
 * Représente une case individuelle appartenant à un bloc 3x3 du Sudoku.
 * Mémorise ses coordonnées locales, sa valeur numérique et son état de verrouillage.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Case
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Indice de ligne de la case à l'intérieur de son bloc 3x3 (compris entre 0 et 2) */
    private int     x;

    /** Indice de colonne de la case à l'intérieur de son bloc 3x3 (compris entre 0 et 2) */
    private int     y;

    /** Valeur numérique inscrite dans la case (0 si la case est vide, ou un chiffre de 1 à 9) */
    private int     nombre;

    /** Indique si le joueur a le droit de modifier cette case ({@code false} pour les valeurs initiales et indices) */
    private boolean estModifiable;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise une case vide (valeur 0) et modifiable aux coordonnées locales spécifiées.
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

    /*-------------------------------*/
    /*            Getters            */
    /*-------------------------------*/

    /**
     * Retourne l'indice de ligne de la case dans son bloc.
     *
     * @return Indice de ligne (0 à 2)
     */
    public int getX() { return this.x; }

    /**
     * Retourne l'indice de colonne de la case dans son bloc.
     *
     * @return Indice de colonne (0 à 2)
     */
    public int getY() { return this.y; }

    /**
     * Retourne la valeur numérique actuellement contenue dans la case.
     *
     * @return Chiffre entre 1 et 9, ou 0 si la case est vide
     */
    public int getNombre() { return this.nombre; }

    /**
     * Indique si la case ne contient aucun chiffre.
     *
     * @return {@code true} si la valeur vaut 0, {@code false} sinon
     */
    public boolean estVide() { return this.nombre == 0; }

    /**
     * Indique si la case peut être modifiée par le joueur.
     *
     * @return {@code true} si la case est jouable, {@code false} si elle est verrouillée
     */
    public boolean estModifiable() { return this.estModifiable; }

    /*-------------------------------*/
    /*            Setters            */
    /*-------------------------------*/

    /**
     * Modifie l'indice de ligne de la case dans son bloc.
     *
     * @param x Nouvel indice de ligne (0 à 2)
     */
    public void setX(int x) { this.x = x; }

    /**
     * Modifie l'indice de colonne de la case dans son bloc.
     *
     * @param y Nouvel indice de colonne (0 à 2)
     */
    public void setY(int y) { this.y = y; }

    /**
     * Affecte un nouveau chiffre à la case uniquement si elle n'est pas verrouillée.
     *
     * @param nombre Chiffre à inscrire (0 pour vider, 1 à 9 sinon)
     */
    public void setNombre(int nombre)
    {
        // Sécurité métier : empêche d'altérer une case dévoilée au départ ou révélée par un indice
        if (this.estModifiable)
            this.nombre = nombre;
    }

    /**
     * Définit si la case peut être modifiée ou doit être verrouillée.
     *
     * @param bool {@code true} pour autoriser la modification, {@code false} pour verrouiller la case
     */
    public void setEstModifiable(boolean bool) { this.estModifiable = bool; }
}