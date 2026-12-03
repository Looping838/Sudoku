package ihm;

import controleur.Controleur;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Écran d'accueil de l'application Sudoku permettant de lancer une partie ou de quitter le jeu.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class PanelAccueil extends JPanel implements ActionListener
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Référence vers le contrôleur de l'application */
    private Controleur ctrl;

    /** Référence vers la fenêtre principale */
    private FrameJeu   frame;

    /** Indice de ce panneau dans {@link FrameJeu} (0) */
    private int        indice;

    /** Bouton principal permettant d'accéder au choix de difficulté */
    private JButton    btnJouer;

    /** Bouton permettant de fermer l'application */
    private JButton    btnQuitter;

    /** Label affichant le logo animé du titre Sudoku */
    private JLabel     lblTitre;

    /** Slogan affiché sous le logo principal */
    private JLabel     lblSousTitre;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise et agence les composants de l'écran d'accueil.
     *
     * @param ctrl   Référence vers le contrôleur
     * @param frame  Référence vers la fenêtre principale
     * @param indice Indice du panneau dans {@link FrameJeu}
     */
    public PanelAccueil(Controleur ctrl, FrameJeu frame, int indice)
    {
        this.setLayout(new GridBagLayout());
        this.setBackground(ConstantesIHM.COULEUR_FOND);

        this.ctrl   = ctrl;
        this.frame  = frame;
        this.indice = indice;

        this.creerComposants();
        this.positionnerComposants();
        this.activerComposants();

        this.setVisible(true);
    }

    /*-------------------------------*/
    /*    Méthodes événementielles   */
    /*-------------------------------*/

    /**
     * Gère les clics sur les boutons Jouer et Quitter.
     *
     * @param e Événement d'action déclenché par le bouton cliqué
     */
    @Override
    public void actionPerformed(ActionEvent e)
    {
        // Bascule vers l'écran de choix de difficulté (indice + 1)
        if (e.getSource() == this.btnJouer)
        {
            this.frame.creerPanelChoixDiff();
            this.frame.setPnl(this.frame.getPnl(this.indice + 1));
        }

        // Ferme proprement l'application
        if (e.getSource() == this.btnQuitter)
        {
            System.exit(0);
        }
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Instancie et met en forme le logo, le sous-titre et les boutons de l'accueil.
     */
    private void creerComposants()
    {
        this.lblTitre = new JLabel(new ImageIcon("./images/logos/Sudoku.gif"));
        this.lblTitre.setFont(new Font("Noto Serif Display Black", Font.BOLD, 80));

        this.lblSousTitre = new JLabel("- Le casse-tête numérique ultime -");
        this.lblSousTitre.setFont(new Font("Noto Serif Display Black", Font.PLAIN, 32));

        this.btnJouer = new JButton("  Jouer !");
        this.btnJouer.setFont(new Font("Noto Serif Display Black", Font.PLAIN, 24));
        this.btnJouer.setBackground(ConstantesIHM.COULEUR_BLEU_LOGO);
        this.btnJouer.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnJouer.setFocusPainted(false);
        this.btnJouer.setPreferredSize(new Dimension(250, 60));

        this.btnQuitter = new JButton("  Quitter");
        this.btnQuitter.setFont(new Font("Noto Serif Display Black", Font.PLAIN, 24));
        this.btnQuitter.setBackground(Color.WHITE);
        this.btnQuitter.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnQuitter.setFocusPainted(false);
        this.btnQuitter.setPreferredSize(new Dimension(250, 60));
    }

    /**
     * Dispose verticalement les éléments centrés à l'aide d'un {@link GridBagLayout}.
     */
    private void positionnerComposants()
    {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx  = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridy  = 0;
        gbc.insets = new Insets(130, 0, 50, 0);
        this.add(this.lblTitre, gbc);

        gbc.gridy  = 1;
        gbc.insets = new Insets(0, 0, 120, 0);
        this.add(this.lblSousTitre, gbc);

        gbc.gridy  = 2;
        gbc.insets = new Insets(50, 0, 20, 0);
        this.add(this.btnJouer, gbc);

        gbc.gridy  = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        this.add(this.btnQuitter, gbc);

        // Ressort vertical absorbant l'espace libre en bas de la fenêtre
        gbc.gridy   = 4;
        gbc.weighty = 1.0;
        this.add(Box.createVerticalGlue(), gbc);
    }

    /**
     * Attache les écouteurs de clic et d'effets visuels au survol aux boutons.
     */
    private void activerComposants()
    {
        this.btnJouer.addActionListener(this);
        this.btnJouer.addMouseListener(new MouseAdapter()
        {
            @Override public void mouseEntered(MouseEvent e)  { btnJouer.setBackground(ConstantesIHM.COULEUR_BLEU_SURVOL); btnJouer.setCursor(new Cursor(Cursor.HAND_CURSOR)); }
            @Override public void mouseExited(MouseEvent e)   { btnJouer.setBackground(ConstantesIHM.COULEUR_BLEU_LOGO);   btnJouer.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); }
            @Override public void mousePressed(MouseEvent e)  { btnJouer.setBackground(ConstantesIHM.COULEUR_BLEU_SURVOL); }
            @Override public void mouseReleased(MouseEvent e) { btnJouer.setBackground(ConstantesIHM.COULEUR_BLEU_LOGO); }
        });

        this.btnQuitter.addActionListener(this);
        this.btnQuitter.addMouseListener(new MouseAdapter()
        {
            @Override public void mouseEntered(MouseEvent e) { btnQuitter.setBackground(ConstantesIHM.COULEUR_GRIS_SURVOL); btnQuitter.setCursor(new Cursor(Cursor.HAND_CURSOR)); }
            @Override public void mouseExited(MouseEvent e)  { btnQuitter.setBackground(Color.WHITE);                     btnQuitter.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); }
            @Override public void mousePressed(MouseEvent e) { btnQuitter.setBackground(ConstantesIHM.COULEUR_GRIS_SURVOL); }
        });
    }
}