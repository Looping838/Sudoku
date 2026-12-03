package ihm;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

/**
 * Classe utilitaire regroupant l'ensemble des constantes graphiques
 * (couleurs, bordures et marges) utilisées dans l'interface Swing du Sudoku.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class ConstantesIHM
{
    /*-------------------------------*/
    /*   Couleurs générales et fonds   */
    /*-------------------------------*/

    /** Couleur blanche utilisée comme fond par défaut des cases et boutons */
    public static final Color COULEUR_DEFAUT             = Color.WHITE;

    /** Couleur gris très clair servant de fond principal aux différents panneaux */
    public static final Color COULEUR_FOND               = new Color(239, 239, 239);

    /** Couleur de fond de la barre de menu supérieure et du bandeau inférieur */
    public static final Color COULEUR_FOND_MENUBAR       = new Color(224, 224, 224);

    /** Couleur grise appliquée aux traits de séparation horizontaux */
    public static final Color COULEUR_SEPARATEUR         = new Color(150, 150, 150);

    /** Couleur totalement transparente pour l'arrière-plan des séparateurs */
    public static final Color COULEUR_FOND_SEPARATEUR    = new Color(0  , 0  , 0  , 0);

    /** Bleu principal de l'identité visuelle du jeu (boutons d'action et pavé) */
    public static final Color COULEUR_BLEU_LOGO          = new Color(109, 149, 221);

    /** Teinte claire utilisée pour simuler l'éclairage sur les bordures en relief */
    public static final Color LUMIERE                    = Color.WHITE;

    /** Teinte grisée utilisée pour simuler l'ombre sur les bordures en relief */
    public static final Color OMBRE                      = Color.LIGHT_GRAY;

    /*-------------------------------*/
    /*   Couleurs d'interaction jeu    */
    /*-------------------------------*/

    /** Bleu pâle appliqué lors de la sélection d'un bouton à bascule */
    public static final Color COULEUR_SELECTION          = new Color(185, 215, 250);

    /** Orange vif encadrant la case actuellement sélectionnée sur le plateau */
    public static final Color COULEUR_ORANGE_SELECTION   = new Color(223, 113, 38 );

    /** Bleu doux affiché lors du relâchement d'un bouton */
    public static final Color COULEUR_PLACE              = new Color(187, 210, 238);

    /** Bleu de survol des cases modifiables et des touches du pavé numérique */
    public static final Color COULEUR_BLEU_SURVOL        = new Color(155, 185, 220);

    /** Gris clair appliqué au survol des boutons secondaires */
    public static final Color COULEUR_GRIS_SURVOL        = new Color(200, 200, 200);

    /** Fond grisé d'un bouton du pavé numérique dont les 9 occurrences sont placées */
    public static final Color COULEUR_GRIS_PLACE         = new Color(225, 230, 235);

    /** Couleur de texte atténuée d'un chiffre du pavé déjà complet */
    public static final Color COULEUR_GRIS_PLACE_LABEL   = new Color(185, 190, 195);

    /*-------------------------------*/
    /*  Couleurs des outils et états   */
    /*-------------------------------*/

    /** Fond bleu ciel indiquant que le mode brouillon est activé */
    public static final Color COULEUR_BROUILLON_ACTIVE   = new Color(223, 242, 255);

    /** Gris ardoise utilisé pour afficher les petits chiffres candidats en mode brouillon */
    public static final Color COULEUR_GRIS_BROUILLON     = new Color(121, 128, 129);

    /** Jaune vif associé à l'outil d'indice */
    public static final Color COULEUR_INDICE_ACTIVE      = new Color(252, 220, 18 );

    /** Vert utilisé pour le bouton Valider et les chiffres corrects lors de la validation */
    public static final Color COULEUR_VERT_VALIDE        = new Color(0  , 150, 0  );

    /** Vert éclairci lors du survol du bouton Valider */
    public static final Color COULEUR_VERT_VALIDE_SURVOL = new Color(0  , 175, 0  );

    /** Rouge corail signalant un chiffre erroné ou un placement interdit */
    public static final Color COULEUR_ROUGE_ERREUR       = new Color(255, 94 , 77 );

    /** Vert appliqué au texte récapitulatif sur l'écran de victoire */
    public static final Color COULEUR_VICTOIRE           = new Color(0  , 150, 0  );

    /** Rouge appliqué au texte récapitulatif sur l'écran de défaite */
    public static final Color COULEUR_DEFAITE            = new Color(255, 0  , 0  );

    /*-------------------------------*/
    /* Couleurs des cartes difficulté  */
    /*-------------------------------*/

    /** Fond vert pastel de la carte de difficulté Facile */
    public static final Color COULEUR_FOND_BOUTON_FACILE = new Color(176, 242, 182);

    /** Fond vert plus soutenu au survol de la carte Facile */
    public static final Color VERT_DIFFICULTE            = new Color(135, 233, 144);

    /** Couleur de l'ombre portée sous la carte Facile */
    public static final Color OMBRE_FACILE               = new Color(135, 233, 144);

    /** Fond jaune pastel de la carte de difficulté Moyen */
    public static final Color COULEUR_FOND_BOUTON_MOYEN  = new Color(254, 243, 199);

    /** Fond ambré au survol de la carte Moyen */
    public static final Color ORANGE_DIFFICULTE          = new Color(253, 224, 130);

    /** Couleur de l'ombre portée sous la carte Moyen */
    public static final Color OMBRE_MOYEN                = new Color(255, 215, 0  );

    /** Fond rose pastel de la carte de difficulté Difficile */
    public static final Color COULEUR_FOND_BOUTON_DIFF   = new Color(254, 226, 226);

    /** Fond rouge clair au survol de la carte Difficile */
    public static final Color ROUGE_DIFFICULTE           = new Color(252, 185, 185);

    /** Couleur de l'ombre portée sous la carte Difficile */
    public static final Color OMBRE_DIFFICILE            = new Color(255, 94 , 77 );

    /*-------------------------------*/
    /*       Bordures et marges        */
    /*-------------------------------*/

    /** Bordure en relief 3D appliquée aux boutons principaux */
    public static final Border RELIEF                       = BorderFactory.createRaisedBevelBorder();

    /** Marge interne standard des boutons (10 px haut/bas, 25 px gauche/droite) */
    public static final Border MARGE                        = BorderFactory.createEmptyBorder(10, 25, 10, 25);

    /** Marge interne compacte dédiée au bouton Gomme */
    public static final Border MARGE_GOMME                  = BorderFactory.createEmptyBorder(2 , 15, 2 , 15);

    /** Marge interne invisible de 3 px compensant l'épaisseur de la bordure de sélection */
    public static final Border BORDURE_INTERIEURE_VIDE      = BorderFactory.createEmptyBorder(3 , 3 , 3 , 3 );

    /** Encadrement orange de 3 px entourant la case actuellement sélectionnée */
    public static final Border BORDURE_INTERIEURE_SELECTION = BorderFactory.createLineBorder(COULEUR_ORANGE_SELECTION, 3);

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Constructeur privé empêchant toute instanciation de cette classe de constantes.
     */
    private ConstantesIHM() {}
}