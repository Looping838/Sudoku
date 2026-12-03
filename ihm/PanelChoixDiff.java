package ihm;

import controleur.Controleur;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.Border;

/**
 * Écran permettant au joueur de choisir le niveau de difficulté (Facile, Moyen ou Difficile)
 * avant de démarrer une partie.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class PanelChoixDiff extends JPanel implements ActionListener
{
    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Référence vers le contrôleur pour initialiser le plateau */
    private Controleur ctrl;

    /** Référence vers la fenêtre principale */
    private FrameJeu   frame;

    /** Indice de ce panneau dans {@link FrameJeu} (1) */
    private int        indice;

    /** Titre principal invitant le joueur à choisir une difficulté */
    private JLabel     lblTitre;

    /** Conteneur alignant horizontalement les 3 cartes de difficulté */
    private JPanel     pnlDifficulte;

    /** Carte de sélection du niveau Facile (5 indices, blocage préventif) */
    private JButton    btnFacile;

    /** Carte de sélection du niveau Moyen (3 indices, blocage préventif) */
    private JButton    btnMoyen;

    /** Carte de sélection du niveau Difficile (1 indice, saisie libre) */
    private JButton    btnDifficile;

    /** Bouton permettant de revenir à l'écran d'accueil */
    private JButton    btnRetour;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Initialise l'écran de sélection de difficulté.
     *
     * @param ctrl   Référence vers le contrôleur
     * @param frame  Référence vers la fenêtre principale
     * @param indice Indice du panneau dans {@link FrameJeu}
     */
    public PanelChoixDiff(Controleur ctrl, FrameJeu frame, int indice)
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
     * Traite le retour à l'accueil ou l'initialisation d'une grille selon la carte cliquée.
     *
     * @param e Événement d'action déclenché
     */
    @Override
    public void actionPerformed(ActionEvent e)
    {
        // Retour direct à l'écran d'accueil (indice - 1)
        if (e.getSource() == this.btnRetour)
        {
            this.frame.setPnl(this.frame.getPnl(this.indice - 1));
            return;
        }

        // Conversion du bouton cliqué en code de difficulté métier (0, 1 ou 2)
        int difficulte = -1;
        if      (e.getSource() == this.btnFacile)    difficulte = 0;
        else if (e.getSource() == this.btnMoyen)     difficulte = 1;
        else if (e.getSource() == this.btnDifficile) difficulte = 2;

        // Initialise le modèle et bascule vers l'écran de jeu (indice + 1)
        if (difficulte != -1)
        {
            this.ctrl.initPlateau(difficulte);
            this.frame.creerPanelJeu();
            this.frame.setPnl(this.frame.getPnl(this.indice + 1));
        }
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    /**
     * Instancie le titre, les trois cartes de difficulté et le bouton de retour.
     */
    private void creerComposants()
    {
        this.lblTitre = new JLabel("Choisissez une difficulté :");
        this.lblTitre.setFont(new Font("Sans-Serif", Font.BOLD, 70));

        this.btnFacile    = this.creerBoutonDifficulte("Facile",    "./images/logos/etoile-pleine.png",  ConstantesIHM.COULEUR_FOND_BOUTON_FACILE);
        this.btnMoyen     = this.creerBoutonDifficulte("Moyen",     "./images/logos/etoile-pleine2.png", ConstantesIHM.COULEUR_FOND_BOUTON_MOYEN);
        this.btnDifficile = this.creerBoutonDifficulte("Difficile", "./images/logos/etoile-pleine3.png", ConstantesIHM.COULEUR_FOND_BOUTON_DIFF);

        this.btnRetour = new JButton("  Retour à l'accueil");
        this.btnRetour.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnRetour.setBackground(Color.WHITE);
        this.btnRetour.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnRetour.setFocusPainted(false);
        this.btnRetour.setPreferredSize(new Dimension(250, 60));
        this.btnRetour.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/accueil.png", 30, 25)));

        this.pnlDifficulte = new JPanel(new GridLayout(1, 3, 25, 0));
        this.pnlDifficulte.setOpaque(false);
    }

    /**
     * Crée une carte de sélection de difficulté avec icône centrée au-dessus du libellé.
     *
     * @param libelle     Nom du niveau affiché
     * @param cheminIcone Chemin vers l'icône d'étoiles associée
     * @param fond        Couleur de fond de la carte
     * @return Carte de difficulté stylisée
     */
    private JButton creerBoutonDifficulte(String libelle, String cheminIcone, Color fond)
    {
        JButton btn = new JButton(libelle);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        btn.setBackground(fond);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(250, 250));
        btn.setIcon(new ImageIcon(this.frame.creerDessins(cheminIcone)));
        btn.setIconTextGap(15);
        return btn;
    }

    /**
     * Dispose verticalement les éléments dans le panneau principal.
     */
    private void positionnerComposants()
    {
        this.pnlDifficulte.add(this.btnFacile);
        this.pnlDifficulte.add(this.btnMoyen);
        this.pnlDifficulte.add(this.btnDifficile);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx  = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridy  = 0;
        gbc.insets = new Insets(180, 0, 80, 0);
        this.add(this.lblTitre, gbc);

        gbc.gridy  = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        this.add(this.pnlDifficulte, gbc);

        gbc.gridy  = 2;
        gbc.insets = new Insets(50, 0, 0, 0);
        this.add(this.btnRetour, gbc);

        gbc.gridy   = 3;
        gbc.weighty = 1.0;
        this.add(Box.createVerticalGlue(), gbc);
    }

    /**
     * Active les écouteurs de clic et d'effets de relief sur tous les boutons.
     */
    private void activerComposants()
    {
        this.activerBoutonDifficulte(this.btnFacile,    ConstantesIHM.COULEUR_FOND_BOUTON_FACILE, ConstantesIHM.VERT_DIFFICULTE,   ConstantesIHM.OMBRE_FACILE);
        this.activerBoutonDifficulte(this.btnMoyen,     ConstantesIHM.COULEUR_FOND_BOUTON_MOYEN,  ConstantesIHM.ORANGE_DIFFICULTE, ConstantesIHM.OMBRE_MOYEN);
        this.activerBoutonDifficulte(this.btnDifficile, ConstantesIHM.COULEUR_FOND_BOUTON_DIFF,   ConstantesIHM.ROUGE_DIFFICULTE,  ConstantesIHM.OMBRE_DIFFICILE);

        this.btnRetour.addActionListener(this);
        this.btnRetour.addMouseListener(new MouseAdapter()
        {
            @Override public void mouseEntered(MouseEvent e) { btnRetour.setBackground(ConstantesIHM.COULEUR_GRIS_SURVOL); btnRetour.setCursor(new Cursor(Cursor.HAND_CURSOR)); }
            @Override public void mouseExited(MouseEvent e)  { btnRetour.setBackground(Color.WHITE);                     btnRetour.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); }
            @Override public void mousePressed(MouseEvent e) { btnRetour.setBackground(Color.WHITE); }
        });
    }

    /**
     * Configure l'ombre portée et le reflet lumineux au survol d'une carte de difficulté.
     *
     * @param btn          Bouton de difficulté à configurer
     * @param fondBase     Couleur de fond au repos
     * @param fondSurvol   Couleur de fond au survol
     * @param couleurOmbre Couleur de l'ombre portée
     */
    private void activerBoutonDifficulte(JButton btn, Color fondBase, Color fondSurvol, Color couleurOmbre)
    {
        Border ombre          = BorderFactory.createMatteBorder(0, 0, 3, 3, couleurOmbre);
        Border lumiere        = BorderFactory.createMatteBorder(2, 2, 0, 0, Color.WHITE);
        Border bordureNormale = BorderFactory.createCompoundBorder(ombre, ConstantesIHM.MARGE);
        Border bordureSurvol  = BorderFactory.createCompoundBorder(BorderFactory.createCompoundBorder(ombre, lumiere), ConstantesIHM.MARGE);

        btn.setBorder(bordureNormale);
        btn.addActionListener(this);
        btn.addMouseListener(new MouseAdapter()
        {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(fondSurvol); btn.setBorder(bordureSurvol);  btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(fondBase);   btn.setBorder(bordureNormale); btn.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); }
        });
    }
}