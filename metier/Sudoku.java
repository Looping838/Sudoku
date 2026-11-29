package metier;

import controleur.Controleur;

public class Sudoku
{
    private Plateau plateau;
    private int     difficulte;
    private Pile    pile;

    public Sudoku(Controleur ctrl, int difficulte)
    {
        this.plateau    = new Plateau();
        this.difficulte = difficulte;
        this.setPlateauJeu();
        this.pile       = new Pile(ctrl);
    }

    public int getDifficulte()
    {
        return this.difficulte;
    }

    public Plateau getPlateau()
    {
        return this.plateau;
    }

    public Pile getPile()
    {
        return this.pile;
    }

    public int getNombre(int lig, int col, int lig2, int col2)
    {
        return this.plateau.getGrille(lig, col).getCase(lig2, col2).getNombre();
    }

    public boolean estCoupAutorise(int lig, int col, int lig2, int col2, int nbr)
    {
        // En mode Difficile (2) ou lors d'un effacement (0), aucun blocage préventif
        if (nbr == 0 || this.difficulte == 2)
        {
            return true;
        }

        int ancien = this.getNombre(lig, col, lig2, col2);
        this.plateau.setNombre(lig, col, lig2, col2, 0);

        boolean conflit = this.plateau.estPresent(lig, col, lig2, col2, nbr)
                       || this.plateau.getGrille(lig, col).estPresent(nbr);

        this.plateau.setNombre(lig, col, lig2, col2, ancien);
        return !conflit;
    }

    public boolean setNbrCase(int lig, int col, int lig2, int col2, int nbr)
    {
        if (!this.estCoupAutorise(lig, col, lig2, col2, nbr))
        {
            return false;
        }

        this.plateau.setNombre(lig, col, lig2, col2, nbr);
        return true;
    }

    public void effacerChiffre(int lig, int col, int lig2, int col2)
    {
        this.plateau.getGrille(lig, col).getCase(lig2, col2).setNombre(0);
    }

    public boolean echangerNbr(int lig1, int col1, int lig2, int col2, int lig3, int col3, int lig4, int col4)
    {
        int nbr1 = this.getNombre(lig1, col1, lig2, col2);
        int nbr2 = this.getNombre(lig3, col3, lig4, col4);

        if (this.difficulte == 0 || this.difficulte == 1)
        {
            this.plateau.setNombre(lig1, col1, lig2, col2, 0);
            this.plateau.setNombre(lig3, col3, lig4, col4, 0);

            boolean ok1 = this.estCoupAutorise(lig1, col1, lig2, col2, nbr2);
            boolean ok2 = this.estCoupAutorise(lig3, col3, lig4, col4, nbr1);

            this.plateau.setNombre(lig1, col1, lig2, col2, nbr1);
            this.plateau.setNombre(lig3, col3, lig4, col4, nbr2);

            if (!ok1 || !ok2)
            {
                return false;
            }
        }

        this.plateau.getGrille(lig1, col1).getCase(lig2, col2).setNombre(nbr2);
        this.plateau.getGrille(lig3, col3).getCase(lig4, col4).setNombre(nbr1);
        return true;
    }

    public boolean estGagne()
    {
        return this.plateau.estResolu();
    }

    public boolean estCaseValide(int lig, int col, int lig2, int col2)
    {
        return this.plateau.estCaseValide(lig, col, lig2, col2);
    }

    public void setPlateauJeu()
    {
        this.plateau.setPlateauJeu(this.difficulte);
    }

    public void donnerIndice()
    {
        this.plateau.donnerIndice();
    }
}