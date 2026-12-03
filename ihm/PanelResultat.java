package ihm;

import controleur.Controleur;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Écran de fin de partie affichant le résultat (victoire ou défaite), les statistiques
 * de temps et de validations restantes, ainsi que les boutons de navigation.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class PanelResultat extends JPanel implements ActionListener
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Référence vers le contrôleur de l'application */
    private Controleur ctrl;

    /** Référence vers la fenêtre principale */
    private FrameJeu   frame;

    /** Indice de ce panneau dans {@link FrameJeu} (3) */
    private int        indice;

    /** Indique si la partie s'est terminée par une victoire ({@code true}) ou une défaite ({@code false}) */
    private boolean    estVictoire;

    /** Bouton permettant de relancer une nouvelle grille de même difficulté */
    private JButton    btnRecommencer;

    /** Bouton permettant de retourner à l'écran d'accueil */
    private JButton    btnAccueil;

    /** Bouton permettant de fermer l'application */
    private JButton    btnQuitter;

    /** Label affichant le visuel animé de victoire ou de défaite */
    private JLabel     lblResultat;

    /** Label affichant le temps total et les validations restantes (ou le message d'échec) */
    private JLabel     lblStats;

    /** Chaîne formatée indiquant le temps total écoulé durant la partie */
    private String     temps;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise l'écran de résultat selon l'issue de la partie.
     *
     * @param ctrl        Référence vers le contrôleur
     * @param frame       Référence vers la fenêtre principale
     * @param indice      Indice du panneau dans {@link FrameJeu}
     * @param estVictoire {@code true} en cas de victoire, {@code false} en cas de défaite
     * @param temps       Chaîne formatée du temps écoulé
     */
    public PanelResultat(Controleur ctrl, FrameJeu frame, int indice, boolean estVictoire, String temps)
    {
        this.setLayout(new GridBagLayout());
        this.setBackground(ConstantesIHM.COULEUR_FOND);

        this.ctrl        = ctrl;
        this.frame       = frame;
        this.indice      = indice;
        this.estVictoire = estVictoire;
        this.temps       = temps;

        this.creerComposants();
        this.positionnerComposants();
        this.activerComposants();

        this.setVisible(true);
    }

    /*-------------------------------*/
    /*    Méthodes événementielles   */
    /*-------------------------------*/

    /**
     * Gère les clics sur les boutons Recommencer, Retour à l'accueil et Quitter.
     *
     * @param e Événement d'action déclenché par le bouton cliqué
     */
    @Override
    public void actionPerformed(ActionEvent e)
    {
        // Retour à l'écran d'accueil avec réinitialisation du modèle métier
        if (e.getSource() == this.btnAccueil)
        {
            this.ctrl.resetJeu();
            this.frame.setPnl(this.frame.getPnl(0));
        }
        // Relance immédiatement une nouvelle grille avec la même difficulté
        else if (e.getSource() == this.btnRecommencer)
        {
            this.frame.restartJeu();
        }
        // Ferme l'application
        else if (e.getSource() == this.btnQuitter)
        {
            System.exit(0);
        }
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Instancie le visuel de résultat, le label de statistiques et les 3 boutons d'action.
     */
    private void creerComposants()
    {
        this.btnAccueil = new JButton("  Retourner à l'accueil");
        this.btnAccueil.setFont(new Font("Sans-Serif", Font.PLAIN, 24));
        this.btnAccueil.setBackground(Color.WHITE);
        this.btnAccueil.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnAccueil.setFocusPainted(false);
        this.btnAccueil.setPreferredSize(new Dimension(400, 60));
        this.btnAccueil.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/accueil.png", 30, 25)));

        this.btnRecommencer = new JButton("  Recommencer une partie");
        this.btnRecommencer.setFont(new Font("Sans-Serif", Font.PLAIN, 24));
        this.btnRecommencer.setBackground(Color.WHITE);
        this.btnRecommencer.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnRecommencer.setFocusPainted(false);
        this.btnRecommencer.setPreferredSize(new Dimension(400, 60));
        this.btnRecommencer.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/restart.png", 35, 35)));

        this.btnQuitter = new JButton("  Quitter");
        this.btnQuitter.setFont(new Font("Sans-Serif", Font.PLAIN, 24));
        this.btnQuitter.setBackground(Color.WHITE);
        this.btnQuitter.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnQuitter.setFocusPainted(false);
        this.btnQuitter.setPreferredSize(new Dimension(400, 60));

        // Adapte le visuel animé et le texte récapitulatif selon l'issue de la partie
        if (this.estVictoire)
        {
            this.lblResultat = new JLabel(new ImageIcon("./images/logos/victoire.gif"));
            this.lblStats    = new JLabel(this.temps + "  |  " + this.frame.getNbValidationsRestantes(), SwingConstants.CENTER);
            this.lblStats.setForeground(ConstantesIHM.COULEUR_VICTOIRE);
        }
        else
        {
            this.lblResultat = new JLabel(new ImageIcon("./images/logos/defaite.gif"));
            this.lblStats    = new JLabel("Vous avez épuisé vos 3 essais de validation.", SwingConstants.CENTER);
            this.lblStats.setForeground(ConstantesIHM.COULEUR_DEFAITE);
        }
        this.lblStats.setFont(new Font("Sans-Serif", Font.BOLD, 24));
    }

    /**
     * Dispose verticalement les éléments centrés sur l'écran de fin de partie.
     */
    private void positionnerComposants()
    {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx  = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridy  = 0;
        gbc.insets = new Insets(100, 0, 30, 0);
        this.add(this.lblResultat, gbc);

        gbc.gridy  = 1;
        gbc.insets = new Insets(0, 0, 60, 0);
        this.add(this.lblStats, gbc);

        gbc.gridy  = 2;
        gbc.insets = new Insets(10, 0, 15, 0);
        this.add(this.btnRecommencer, gbc);

        gbc.gridy  = 3;
        gbc.insets = new Insets(0, 0, 15, 0);
        this.add(this.btnAccueil, gbc);

        gbc.gridy  = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        this.add(this.btnQuitter, gbc);

        // Ressort vertical absorbant l'espace libre en bas de l'écran
        gbc.gridy   = 5;
        gbc.weighty = 1.0;
        this.add(Box.createVerticalGlue(), gbc);
    }

    /**
     * Attache les écouteurs de clic et d'effets de survol aux trois boutons.
     */
    private void activerComposants()
    {
        JButton[] boutons = { this.btnRecommencer, this.btnAccueil, this.btnQuitter };
        for (JButton btn : boutons)
        {
            btn.addActionListener(this);
            btn.addMouseListener(new MouseAdapter()
            {
                @Override public void mouseEntered(MouseEvent e) { btn.setBackground(ConstantesIHM.COULEUR_GRIS_SURVOL); btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); }
                @Override public void mouseExited(MouseEvent e)  { btn.setBackground(Color.WHITE);                     btn.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); }
                @Override public void mousePressed(MouseEvent e) { btn.setBackground(ConstantesIHM.COULEUR_GRIS_SURVOL); }
            });
        }
    }
}