package metier;

import controleur.Controleur;
import java.util.ArrayList;
import java.util.List;

/**
 * Gère l'historique dynamique des coups (placement, effacement, échange) afin de permettre leur annulation.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Pile
{
    /*--- Attributs ---*/
    private List<String> pile;
    private Controleur   ctrl;

    /*--- Constructeur ---*/
    /**
     * Initialise une pile d'historique vide reliée au contrôleur.
     *
     * @param ctrl Référence vers le contrôleur de l'application
     */
    public Pile(Controleur ctrl)
    {
        this.pile = new ArrayList<>();
        this.ctrl = ctrl;
    }

    /*--- Getters ---*/
    /** @return {@code true} si aucune action n'est enregistrée dans l'historique */
    public boolean estVide()
    {
        return this.pile.isEmpty();
    }

    /*--- Méthodes utilitaires ---*/
    /**
     * Ajoute une action sérialisée au sommet de la pile.
     *
     * @param action Chaîne décrivant l'opération effectuée
     */
    public void empiler(String action)
    {
        this.pile.add(action);
    }

    /** Retire la dernière action enregistrée (LIFO) et déclenche son opération inverse. */
    public void depiler()
    {
        // On ne dépile que s'il reste au moins un coup dans l'historique
        if (!this.pile.isEmpty())
        {
            String derniereAction = this.pile.remove(this.pile.size() - 1);
            this.decomposeur(derniereAction);
        }
    }

    /** Vide intégralement l'historique des actions (utilisé lors d'une réinitialisation). */
    public void viderPile()
    {
        this.pile.clear();
    }

    /**
     * Découpe une chaîne d'action enregistrée et exécute l'opération inverse via le contrôleur.
     *
     * @param res Chaîne sérialisée au format {@code "action valeur [ligB,colB] [ligC,colC]"}
     */
    public void decomposeur(String res)
    {
        if (res == null || res.isBlank())
            return;

        // Nettoyage des crochets et virgules pour extraire le nom de l'action et ses paramètres entiers
        String[] parties = res.replaceAll("[\\[\\],]", " ").trim().split("\\s+");
        String action    = parties[0];

        switch (action)
        {
            // Annulation d'un placement : on restaure l'ancienne valeur (0 si la case était vide)
            case "setNbrCase" ->
            {
                int val  = Integer.parseInt(parties[1]);
                int lig1 = Integer.parseInt(parties[2]);
                int col1 = Integer.parseInt(parties[3]);
                int lig2 = Integer.parseInt(parties[4]);
                int col2 = Integer.parseInt(parties[5]);

                if (val == 0)
                    this.ctrl.effacerChiffre(lig1, col1, lig2, col2);
                else
                    this.ctrl.setNbrCase(lig1, col1, lig2, col2, val);
            }

            // Annulation d'un effacement : on réinscrit le chiffre qui avait été supprimé
            case "effacerChiffre" ->
            {
                int val  = Integer.parseInt(parties[1]);
                int lig1 = Integer.parseInt(parties[2]);
                int col1 = Integer.parseInt(parties[3]);
                int lig2 = Integer.parseInt(parties[4]);
                int col2 = Integer.parseInt(parties[5]);

                this.ctrl.setNbrCase(lig1, col1, lig2, col2, val);
            }

            // Annulation d'un échange : on ré-échange les deux mêmes cases pour rétablir leur position initiale
            case "echangerNbr" ->
            {
                int lig1 = Integer.parseInt(parties[1]);
                int col1 = Integer.parseInt(parties[2]);
                int lig2 = Integer.parseInt(parties[3]);
                int col2 = Integer.parseInt(parties[4]);
                int lig3 = Integer.parseInt(parties[5]);
                int col3 = Integer.parseInt(parties[6]);
                int lig4 = Integer.parseInt(parties[7]);
                int col4 = Integer.parseInt(parties[8]);

                this.ctrl.echangerNbr(lig1, col1, lig2, col2, lig3, col3, lig4, col4);
            }

            default -> System.err.println("Action inconnue : " + action);
        }
    }

    /** @return Représentation textuelle de la pile pour le débogage */
    public String afficherPile()
    {
        return this.pile.toString();
    }
}