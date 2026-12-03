package ihm;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

/**
 * Classe utilitaire centralisant les constantes graphiques (couleurs, bordures et marges) de l'interface.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class ConstantesIHM
{
    /*--- Couleurs générales et fonds ---*/
    public static final Color COULEUR_DEFAUT             = Color.WHITE;
    public static final Color COULEUR_FOND               = new Color(239, 239, 239);
    public static final Color COULEUR_FOND_MENUBAR       = new Color(224, 224, 224);
    public static final Color COULEUR_SEPARATEUR         = new Color(150, 150, 150);
    public static final Color COULEUR_FOND_SEPARATEUR    = new Color(0  , 0  , 0  , 0);
    public static final Color COULEUR_BLEU_LOGO          = new Color(109, 149, 221);
    public static final Color LUMIERE                    = Color.WHITE;
    public static final Color OMBRE                      = Color.LIGHT_GRAY;

    /*--- Couleurs d'interaction et de plateau ---*/
    public static final Color COULEUR_SELECTION          = new Color(185, 215, 250);
    public static final Color COULEUR_ORANGE_SELECTION   = new Color(223, 113, 38 );
    public static final Color COULEUR_PLACE              = new Color(187, 210, 238);
    public static final Color COULEUR_BLEU_SURVOL        = new Color(155, 185, 220);
    public static final Color COULEUR_GRIS_SURVOL        = new Color(200, 200, 200);
    public static final Color COULEUR_GRIS_PLACE         = new Color(225, 230, 235);
    public static final Color COULEUR_GRIS_PLACE_LABEL   = new Color(185, 190, 195);

    /*--- Couleurs des outils et états de jeu ---*/
    public static final Color COULEUR_BROUILLON_ACTIVE   = new Color(223, 242, 255);
    public static final Color COULEUR_GRIS_BROUILLON     = new Color(121, 128, 129);
    public static final Color COULEUR_INDICE_ACTIVE      = new Color(252, 220, 18 );
    public static final Color COULEUR_VERT_VALIDE        = new Color(0  , 150, 0  );
    public static final Color COULEUR_VERT_VALIDE_SURVOL = new Color(0  , 175, 0  );
    public static final Color COULEUR_ROUGE_ERREUR       = new Color(255, 94 , 77 );
    public static final Color COULEUR_VICTOIRE           = new Color(0  , 150, 0  );
    public static final Color COULEUR_DEFAITE            = new Color(255, 0  , 0  );

    /*--- Couleurs des niveaux de difficulté ---*/
    public static final Color COULEUR_FOND_BOUTON_FACILE = new Color(176, 242, 182);
    public static final Color VERT_DIFFICULTE            = new Color(135, 233, 144);
    public static final Color OMBRE_FACILE               = new Color(135, 233, 144);
    public static final Color COULEUR_FOND_BOUTON_MOYEN  = new Color(254, 243, 199);
    public static final Color ORANGE_DIFFICULTE          = new Color(253, 224, 130);
    public static final Color OMBRE_MOYEN                = new Color(255, 215, 0  );
    public static final Color COULEUR_FOND_BOUTON_DIFF   = new Color(254, 226, 226);
    public static final Color ROUGE_DIFFICULTE           = new Color(252, 185, 185);
    public static final Color OMBRE_DIFFICILE            = new Color(255, 94 , 77 );

    /*--- Bordures et marges ---*/
    public static final Border RELIEF                       = BorderFactory.createRaisedBevelBorder();
    public static final Border MARGE                        = BorderFactory.createEmptyBorder(10, 25, 10, 25);
    public static final Border MARGE_GOMME                  = BorderFactory.createEmptyBorder(2 , 15, 2 , 15);
    public static final Border BORDURE_INTERIEURE_VIDE      = BorderFactory.createEmptyBorder(3 , 3 , 3 , 3 );
    public static final Border BORDURE_INTERIEURE_SELECTION = BorderFactory.createLineBorder(COULEUR_ORANGE_SELECTION, 3);

    /** Constructeur privé empêchant l'instanciation de cette classe utilitaire. */
    private ConstantesIHM() {}
}