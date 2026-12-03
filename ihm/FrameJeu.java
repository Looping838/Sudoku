package ihm;

import controleur.Controleur;
import java.awt.*;
import javax.swing.*;

/**
 * Fenêtre principale de l'application Sudoku gérant l'affichage et la navigation
 * entre les quatre écrans du jeu (accueil, difficulté, plateau et résultat).
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class FrameJeu extends JFrame
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Référence vers le contrôleur de l'application */
    private Controleur ctrl;

    /** Panneau actuellement affiché au centre de la fenêtre */
    private JPanel     panelActif;

    /** Tableau stockant les 4 écrans : [0]=Accueil, [1]=ChoixDiff, [2]=Jeu, [3]=Resultat */
    private JPanel[]   tabPanel;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise la fenêtre plein écran, son icône et affiche l'écran d'accueil.
     *
     * @param ctrl Référence vers le contrôleur de l'application
     */
    public FrameJeu(Controleur ctrl)
    {
        this.ctrl = ctrl;
        this.setTitle("Sudoku");
        this.setSize(800, 800);
        this.setLayout(new BorderLayout());

        ImageIcon icone = new ImageIcon("./images/icones/sudoku.png");
        this.setIconImage(icone.getImage());

        // Initialisation du tableau des vues avec l'écran d'accueil en position 0
        this.tabPanel    = new JPanel[4];
        this.tabPanel[0] = new PanelAccueil(this.ctrl, this, 0);

        this.panelActif = this.tabPanel[0];
        this.add(this.panelActif, BorderLayout.CENTER);

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.setVisible(true);
    }

    /*-------------------------------*/
    /*            Getters            */
    /*-------------------------------*/

    /**
     * Retourne le panneau enregistré à l'indice spécifié.
     *
     * @param indice Indice du panneau dans {@code tabPanel} (0 à 3)
     * @return Panneau correspondant
     */
    public JPanel getPnl(int indice) { return this.tabPanel[indice]; }

    /**
     * Retourne le texte formaté indiquant le nombre de validations restantes de la partie.
     *
     * @return Chaîne récapitulative des validations restantes
     */
    public String getNbValidationsRestantes()
    {
        return String.format("Nombre de validations restantes : %d ", ((PanelJeu) this.tabPanel[2]).getNbValidationsRestantes());
    }

    /*-------------------------------*/
    /*            Setters            */
    /*-------------------------------*/

    /**
     * Remplace le panneau affiché au centre de la fenêtre et rafraîchit l'affichage.
     *
     * @param pnl Nouveau panneau à afficher
     */
    public void setPnl(JPanel pnl)
    {
        this.remove(this.panelActif);
        this.panelActif = pnl;
        this.add(this.panelActif);

        this.repaint();
        this.revalidate();
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Affiche ou masque la barre de menu supérieure du panneau de jeu.
     *
     * @param estVisible {@code true} pour afficher la barre de menu, {@code false} pour la masquer
     */
    public void cacherMenuBar(boolean estVisible)
    {
        ((PanelJeu) this.tabPanel[2]).cacherMenuBar(estVisible);
    }

    /**
     * Instancie l'écran de sélection de la difficulté.
     */
    public void creerPanelChoixDiff()
    {
        this.tabPanel[1] = new PanelChoixDiff(this.ctrl, this, 1);
    }

    /**
     * Instancie l'écran principal de jeu.
     */
    public void creerPanelJeu()
    {
        this.tabPanel[2] = new PanelJeu(this.ctrl, this, 2);
    }

    /**
     * Instancie et affiche l'écran de fin de partie (victoire ou défaite).
     *
     * @param estVictoire {@code true} si le joueur a gagné, {@code false} sinon
     * @param temps       Temps écoulé formaté durant la partie
     */
    public void afficherPanelResultat(boolean estVictoire, String temps)
    {
        this.tabPanel[3] = new PanelResultat(this.ctrl, this, 3, estVictoire, temps);
        this.setPnl(this.tabPanel[3]);
    }

    /**
     * Réinitialise le moteur métier et relance une nouvelle grille avec la même difficulté.
     */
    public void restartJeu()
    {
        this.ctrl.resetJeu();
        this.creerPanelJeu();
        this.setPnl(this.tabPanel[2]);
    }

    /**
     * Charge une image depuis un chemin relatif et la redimensionne avec lissage.
     *
     * @param chemin   Chemin relatif vers le fichier image
     * @param longueur Largeur souhaitée en pixels
     * @param largeur  Hauteur souhaitée en pixels
     * @return Image redimensionnée
     */
    public Image creerImages(String chemin, int longueur, int largeur)
    {
        return new ImageIcon(chemin).getImage().getScaledInstance(longueur, largeur, Image.SCALE_SMOOTH);
    }

    /**
     * Charge une image à sa résolution native.
     *
     * @param chemin Chemin relatif vers le fichier image
     * @return Image chargée
     */
    public Image creerDessins(String chemin)
    {
        return new ImageIcon(chemin).getImage();
    }
}