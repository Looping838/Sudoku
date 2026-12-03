package metier;

import controleur.Controleur;
import java.util.ArrayList;
import java.util.List;

/**
 * Gère l'historique dynamique des actions du joueur (placement, effacement, échange)
 * selon une structure LIFO (dernier entré, premier sorti) pour la fonction d'annulation.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class Pile
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Liste séquentielle mémorisant les opérations effectuées sous forme de chaînes descriptives */
    private List<String> pile;

    /** Référence vers le contrôleur permettant d'exécuter l'opération inverse lors d'un dépilage */
    private Controleur   ctrl;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise une pile d'historique vide reliée au contrôleur de l'application.
     *
     * @param ctrl Référence vers le contrôleur
     */
    public Pile(Controleur ctrl)
    {
        this.pile = new ArrayList<>();
        this.ctrl = ctrl;
    }

    /*-------------------------------*/
    /*            Getters            */
    /*-------------------------------*/

    /**
     * Indique si l'historique des actions est actuellement vide.
     *
     * @return {@code true} si aucun coup n'est enregistré, {@code false} sinon
     */
    public boolean estVide()
    {
        return this.pile.isEmpty();
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Ajoute une action sérialisée au sommet de la pile.
     *
     * @param action Chaîne décrivant l'opération effectuée et ses coordonnées
     */
    public void empiler(String action)
    {
        this.pile.add(action);
    }

    /**
     * Retire la dernière action enregistrée au sommet de la pile et déclenche son annulation.
     */
    public void depiler()
    {
        // On vérifie que la pile contient au moins un coup avant d'extraire le dernier élément
        if (!this.pile.isEmpty())
        {
            String derniereAction = this.pile.remove(this.pile.size() - 1);
            this.decomposeur(derniereAction);
        }
    }

    /**
     * Vide intégralement l'historique des actions (appelé lors d'une réinitialisation du plateau).
     */
    public void viderPile()
    {
        this.pile.clear();
    }

    /**
     * Analyse une chaîne d'action enregistrée et appelle le contrôleur pour exécuter l'opération inverse.
     *
     * @param res Chaîne sérialisée au format {@code "action valeur [ligB,colB] [ligC,colC]"}
     */
    public void decomposeur(String res)
    {
        // Ignore toute chaîne nulle ou vide par sécurité
        if (res == null || res.isBlank())
            return;

        // Remplace les crochets et virgules par des espaces pour isoler chaque jeton numérique
        String[] parties = res.replaceAll("[\\[\\],]", " ").trim().split("\\s+");
        String action    = parties[0];

        switch (action)
        {
            // Annulation d'un placement : on restaure la valeur précédente (ou on vide si c'était 0)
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

            // Annulation d'un effacement : on réinscrit le chiffre qui avait été retiré
            case "effacerChiffre" ->
            {
                int val  = Integer.parseInt(parties[1]);
                int lig1 = Integer.parseInt(parties[2]);
                int col1 = Integer.parseInt(parties[3]);
                int lig2 = Integer.parseInt(parties[4]);
                int col2 = Integer.parseInt(parties[5]);

                this.ctrl.setNbrCase(lig1, col1, lig2, col2, val);
            }

            // Annulation d'un échange : on permute à nouveau les deux cases concernées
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

    /**
     * Retourne une représentation textuelle du contenu de la pile (utile pour le débogage).
     *
     * @return Chaîne listant les actions empilées
     */
    public String afficherPile()
    {
        return this.pile.toString();
    }
}