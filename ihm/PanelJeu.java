package ihm;

import controleur.Controleur;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.*;
import java.util.Collections;
import javax.swing.*;
import javax.swing.border.Border;

public class PanelJeu extends JPanel implements ActionListener
{
    /** Nombre maximal d'essais de validation autorisés par partie */
    private static final int NB_VALIDATIONS_MAX = 3;

    private JPanel[][][][]   tabPnlCases;

    private Controleur       ctrl;
    private FrameJeu         frame;
    private int              indice;

    private Dimension        tailleEcran;
    private int              taillePlateau;
    private int              tailleBoutonPave;
    private int              tailleBoutonOutil;

    private int              ligCaseSelect;
    private int              colCaseSelect;
    private int              ligBlocSelect;
    private int              colBlocSelect;

    private JPanel           pnlHaut;
    private JPanel           pnlCentre;
    private JPanel           pnlBas;

    private JPanel           pnlBandeau;
    private JPanel           pnlPlateau;
    private JPanel           pnlNbres;
    private JPanel           pnlBoutons;
    private JPanel           pnlOutils;
    private JPanel           pnlColonneDroite;

    private JSeparator       separateurBas;

    private JLabel           lblValidation;
    private JLabel           lblNbValidations;

    private JButton          btnValide;
    private JButton          btnReset;
    private JButton          btnRestart;
    private JButton          btnAccueil;
    private JButton          btnAnnuler;
    private JButton          btnGomme;
    private JButton          btnIndice;
    private JButton          btnBrouillon;

    private ButtonGroup      grpBtn;
    private JToggleButton    btnActif;

    private JMenuBar         barreMenu;

    private Border[][][][]   tabBorduresNormales;
    private Border[][][][]   tabBorduresSelection;

    private boolean          modeValidation = false;
    private boolean          modeBrouillon  = false;

    private int              nbIndicesRestants;
    private int              nbValidationsRestantes;

    private long             tempsDebut;

    public PanelJeu(Controleur ctrl, FrameJeu frame, int indice)
    {
        UIManager.put("ToggleButton.select", ConstantesIHM.COULEUR_SELECTION);
        UIManager.put("ToggleButton.disabledText", Color.BLACK);

        this.setLayout(new BorderLayout());
        this.setBackground(ConstantesIHM.COULEUR_FOND);

        this.ctrl   = ctrl;
        this.frame  = frame;
        this.indice = indice;

        this.creerComposants();
        this.positionnerComposants();
        this.activerComposants();

        this.setVisible(true);
    }

    public int getNbValidationsRestantes()
    {
        return this.nbValidationsRestantes;
    }

    public String getTempsEcoule()
    {
        long tempsTotalSecondes = (System.currentTimeMillis() - this.tempsDebut) / 1000;
        return String.format("Temps total : %02d:%02d ", tempsTotalSecondes / 60, tempsTotalSecondes % 60);
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() instanceof JToggleButton btnClique)
        {
            int valCliquee = Integer.parseInt(btnClique.getActionCommand());
            if (this.ctrl.estComplet(valCliquee))
            {
                this.grpBtn.clearSelection();
                return;
            }

            if (this.btnActif == btnClique)
            {
                this.grpBtn.clearSelection();
                this.btnActif = null;
            }
            else
            {
                this.btnActif = btnClique;
            }

            if (this.grpBtn != null)
            {
                for (AbstractButton btn : Collections.list(this.grpBtn.getElements()))
                {
                    if (btn.getBackground() != ConstantesIHM.COULEUR_GRIS_PLACE)
                    {
                        btn.setBackground(btn.isSelected() ? ConstantesIHM.COULEUR_BLEU_LOGO : Color.WHITE);
                        btn.setForeground(btn.isSelected() ? Color.WHITE : ConstantesIHM.COULEUR_BLEU_LOGO);
                    }
                }
            }

            this.ligBlocSelect = -1;
            this.colBlocSelect = -1;
            this.ligCaseSelect = -1;
            this.colCaseSelect = -1;
            this.majPlateau();
        }

        if (e.getSource() == this.btnGomme)
        {
            if (this.ligBlocSelect != -1 && this.colBlocSelect != -1 && this.ligCaseSelect != -1 && this.colCaseSelect != -1)
            {
                JLabel lblContenu = (JLabel) tabPnlCases[this.ligBlocSelect][this.colBlocSelect][this.ligCaseSelect][this.colCaseSelect].getComponent(0);
                String chiffreEfface = lblContenu.getText();

                if (this.ctrl.estCaseModifiable(this.ligBlocSelect, this.colBlocSelect, this.ligCaseSelect, this.colCaseSelect))
                {
                    this.ctrl.effacerChiffre(this.ligBlocSelect, this.colBlocSelect, this.ligCaseSelect, this.colCaseSelect);

                    lblContenu.setText("");
                    lblContenu.setForeground(null);

                    if (!chiffreEfface.equals("") && !chiffreEfface.equals("0") && this.grpBtn != null)
                    {
                        for (AbstractButton btn : Collections.list(this.grpBtn.getElements()))
                        {
                            if (btn.getActionCommand().equals(chiffreEfface))
                            {
                                btn.setBackground(Color.WHITE);
                                break;
                            }
                        }
                    }
                }

                this.modeValidation = false;
                this.ligBlocSelect = -1;
                this.colBlocSelect = -1;
                this.ligCaseSelect = -1;
                this.colCaseSelect = -1;
                this.majBoutons();
                this.majPlateau();
            }
        }

        if (e.getSource() == this.btnIndice)
        {
            if (this.nbIndicesRestants > 0)
            {
                this.nbIndicesRestants--;
                this.btnIndice.setText("  " + this.nbIndicesRestants);

                if (this.nbIndicesRestants == 0)
                {
                    this.btnIndice.setBackground(Color.WHITE);
                    this.btnIndice.setEnabled(false);
                    this.btnIndice.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                    if (this.btnIndice.getMousePosition() != null)
                        this.pnlOutils.setCursor(java.awt.dnd.DragSource.DefaultCopyNoDrop);
                }

                this.ctrl.donnerIndice();

                this.ligCaseSelect = -1;
                this.colCaseSelect = -1;
                this.ligBlocSelect = -1;
                this.colBlocSelect = -1;

                this.modeValidation = false;
                this.majPlateau();
                this.majBoutons();
            }
        }

        if (e.getSource() == this.btnBrouillon)
        {
            this.modeBrouillon = !this.modeBrouillon;
            this.ligBlocSelect = -1;
            this.colBlocSelect = -1;
            this.ligCaseSelect = -1;
            this.colCaseSelect = -1;

            if (this.modeBrouillon)
            {
                this.btnBrouillon.setBackground(ConstantesIHM.COULEUR_BROUILLON_ACTIVE);
            }
            else
            {
                this.btnBrouillon.setBackground(Color.WHITE);
            }

            this.majPlateau();
        }

        if (e.getSource() == this.btnValide)
        {
            this.modeValidation = true;
            this.ligBlocSelect = -1;
            this.colBlocSelect = -1;
            this.ligCaseSelect = -1;
            this.colCaseSelect = -1;
            this.majPlateau();

            if (!this.ctrl.estGagne())
            {
                this.nbValidationsRestantes--;
                this.majAffichageValidation();

                if (this.nbValidationsRestantes <= 0)
                {
                    this.cacherMenuBar(false);
                    this.frame.afficherPanelResultat(false, "");
                    this.frame.setPnl(this.frame.getPnl(this.indice + 1));
                    this.ctrl.resetJeu();
                }
            }
            else
            {
                this.btnGomme.setEnabled(false);
                for (AbstractButton btn : Collections.list(this.grpBtn.getElements()))
                    btn.setEnabled(false);

                this.cacherMenuBar(false);
                this.frame.afficherPanelResultat(true, this.getTempsEcoule());
            }
        }

        if (e.getSource() == this.btnReset)
        {
            this.reset();
        }

        if (e.getSource() == this.btnRestart)
        {
            this.restart();
        }

        if (e.getSource() == this.btnAnnuler)
        {
            this.ctrl.depilerCase();
            this.majBoutons();
            this.majPlateau();
        }

        if (e.getSource() == this.btnAccueil)
        {
            this.frame.setPnl(this.frame.getPnl(0));
            this.cacherMenuBar(false);
        }
    }

    /*-------------------------------*/
    /*      Méthodes utilitaires     */
    /*-------------------------------*/

    public void cacherMenuBar(boolean estVisible)
    {
        this.barreMenu.setVisible(estVisible);
    }

    private void creerComposants()
    {
        this.tailleEcran       = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        this.taillePlateau     = (int) (tailleEcran.height * 0.55);
        this.tailleBoutonPave  = (int) (taillePlateau * 0.15);
        this.tailleBoutonOutil = (this.tailleBoutonPave * 3) + 20;

        this.tabPnlCases       = new JPanel[3][3][3][3];

        this.ligCaseSelect     = -1; this.colCaseSelect = -1;
        this.ligBlocSelect     = -1; this.colBlocSelect = -1;
        this.tempsDebut        = System.currentTimeMillis();

        this.pnlHaut           = new JPanel(new BorderLayout());
        this.pnlHaut.setOpaque(false);

        this.pnlBandeau        = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 15));
        this.pnlBandeau.setOpaque(false);

        this.lblValidation     = new JLabel("Nombre de validations restantes :");
        this.lblValidation.setFont(new Font("Sans-Serif", Font.BOLD, 18));

        this.lblNbValidations  = new JLabel();
        this.lblNbValidations.setFont(new Font("Sans-Serif", Font.BOLD, 18));
        this.lblNbValidations.setIcon(new ImageIcon(this.frame.creerDessins("./images/logos/coeur.png")));
        this.lblNbValidations.setHorizontalTextPosition(SwingConstants.RIGHT);
        this.lblNbValidations.setIconTextGap(6);
        this.initNbValidations();

        this.pnlCentre         = new JPanel(new GridBagLayout());
        this.pnlCentre.setOpaque(false);

        this.pnlPlateau        = new JPanel(new GridLayout(3, 3));
        this.pnlPlateau.setPreferredSize(new Dimension(this.taillePlateau, this.taillePlateau));
        this.pnlPlateau.setBackground(ConstantesIHM.COULEUR_FOND);

        this.pnlBas            = new JPanel(new BorderLayout());
        this.pnlBas.setOpaque(false);

        this.pnlBoutons        = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        this.pnlBoutons.setBackground(ConstantesIHM.COULEUR_FOND_MENUBAR);

        this.pnlNbres          = new JPanel(new GridLayout(3, 3, 10, 10));
        this.pnlNbres.setBackground(ConstantesIHM.COULEUR_FOND);

        this.pnlOutils         = new JPanel(new GridBagLayout());
        this.pnlOutils.setOpaque(false);

        this.pnlColonneDroite  = new JPanel(new GridBagLayout());
        this.pnlColonneDroite.setOpaque(false);

        this.separateurBas     = new JSeparator(SwingConstants.HORIZONTAL);
        this.separateurBas.setForeground(ConstantesIHM.COULEUR_SEPARATEUR);
        this.separateurBas.setBackground(ConstantesIHM.COULEUR_FOND_SEPARATEUR);

        this.dessinerPlateau();

        this.btnValide         = new JButton("  Valider");
        this.btnValide.setBackground(ConstantesIHM.COULEUR_VERT_VALIDE);
        this.btnValide.setForeground(Color.WHITE);
        this.btnValide.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnValide.setPreferredSize(new Dimension(tailleEcran.width / 6, 50));
        this.btnValide.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/valide.png", 30, 30)));
        this.btnValide.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnValide.setFocusPainted(false);

        this.btnReset          = new JButton("  Réinitialiser le plateau");
        this.btnReset.setBackground(Color.WHITE);
        this.btnReset.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnReset.setPreferredSize(new Dimension(tailleEcran.width / 6, 50));
        this.btnReset.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/reset.png", 30, 25)));
        this.btnReset.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnReset.setFocusPainted(false);

        this.btnRestart        = new JButton("  Recommencer une partie");
        this.btnRestart.setBackground(Color.WHITE);
        this.btnRestart.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnRestart.setPreferredSize(new Dimension(tailleEcran.width / 6, 50));
        this.btnRestart.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/restart.png", 35, 35)));
        this.btnRestart.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnRestart.setFocusPainted(false);

        this.btnAnnuler        = new JButton("  Annuler");
        this.btnAnnuler.setBackground(Color.WHITE);
        this.btnAnnuler.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnAnnuler.setPreferredSize(new Dimension(tailleEcran.width / 6, 50));
        this.btnAnnuler.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/annuler.png", 30, 25)));
        this.btnAnnuler.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnAnnuler.setFocusPainted(false);
        this.btnAnnuler.setEnabled(false);

        this.btnAccueil        = new JButton("  Retourner à l'accueil");
        this.btnAccueil.setBackground(Color.WHITE);
        this.btnAccueil.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnAccueil.setPreferredSize(new Dimension(tailleEcran.width / 6, 50));
        this.btnAccueil.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/accueil.png", 30, 25)));
        this.btnAccueil.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnAccueil.setFocusPainted(false);

        this.dessinerBoutons();

        this.btnGomme          = new JButton("");
        this.btnGomme.setBackground(Color.WHITE);
        this.btnGomme.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE_GOMME));
        this.btnGomme.setPreferredSize(new Dimension((this.tailleBoutonOutil - 10) / 2, 50));
        this.btnGomme.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/gomme.png", 30, 30)));
        this.btnGomme.setFocusPainted(false);

        this.btnIndice         = new JButton("");
        this.btnIndice.setBackground(Color.WHITE);
        this.btnIndice.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnIndice.setPreferredSize(new Dimension((this.tailleBoutonOutil - 10) / 2, 50));
        this.btnIndice.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/indice.png", 40, 35)));
        this.btnIndice.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnIndice.setFocusPainted(false);

        this.initBoutonIndice();

        this.btnBrouillon      = new JButton("  Mode Brouillon");
        this.btnBrouillon.setBackground(Color.WHITE);
        this.btnBrouillon.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnBrouillon.setPreferredSize(new Dimension(this.tailleBoutonOutil, 50));
        this.btnBrouillon.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/brouillon.png", 30, 25)));
        this.btnBrouillon.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnBrouillon.setFocusPainted(false);
    }

    private void positionnerComposants()
    {
        this.creerMenuBar();

        this.pnlBoutons.add(this.btnValide);
        this.pnlBoutons.add(this.btnReset);
        this.pnlBoutons.add(this.btnRestart);
        this.pnlBoutons.add(this.btnAnnuler);
        this.pnlBoutons.add(this.btnAccueil);

        this.pnlBandeau.add(lblValidation);
        this.pnlBandeau.add(lblNbValidations);

        this.pnlHaut.add(pnlBandeau, BorderLayout.CENTER);

        GridBagConstraints gbcOutils = new GridBagConstraints();
        gbcOutils.fill = GridBagConstraints.BOTH;

        gbcOutils.gridx = 0; gbcOutils.gridy = 0; gbcOutils.gridwidth = 1;
        gbcOutils.insets = new Insets(15, 0, 0, 5);
        pnlOutils.add(this.btnGomme, gbcOutils);

        gbcOutils.gridx = 1; gbcOutils.gridy = 0;
        gbcOutils.insets = new Insets(15, 5, 0, 0);
        pnlOutils.add(this.btnIndice, gbcOutils);

        gbcOutils.gridx = 0; gbcOutils.gridy = 1; gbcOutils.gridwidth = 2;
        gbcOutils.insets = new Insets(10, 0, 0, 0);
        pnlOutils.add(this.btnBrouillon, gbcOutils);

        GridBagConstraints gbcDroite = new GridBagConstraints();
        gbcDroite.gridx = 0;
        gbcDroite.gridy = 0;
        this.pnlColonneDroite.add(this.pnlNbres, gbcDroite);
        gbcDroite.gridy = 1;
        gbcDroite.insets = new Insets(38, 0, 0, 0);
        this.pnlColonneDroite.add(this.pnlOutils, gbcDroite);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 100);
        this.pnlCentre.add(this.pnlPlateau, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        this.pnlCentre.add(this.pnlColonneDroite, gbc);

        pnlBas.add(separateurBas, BorderLayout.NORTH);
        pnlBas.add(pnlBoutons, BorderLayout.CENTER);

        this.add(pnlHaut, BorderLayout.NORTH);
        this.add(this.pnlCentre, BorderLayout.CENTER);
        this.add(pnlBas, BorderLayout.SOUTH);
    }

    /**
     * Méthode utilitaire qui attache les écouteurs d'événements et le raccourci clavier Ctrl+Z.
     */
    private void activerComposants()
    {
        this.configurerSurvolBouton(this.btnGomme,   Color.WHITE, ConstantesIHM.COULEUR_GRIS_SURVOL, Color.BLACK);
        this.configurerSurvolBouton(this.btnIndice,  Color.WHITE, ConstantesIHM.COULEUR_GRIS_SURVOL, Color.BLACK);
        this.configurerSurvolBouton(this.btnReset,   Color.WHITE, ConstantesIHM.COULEUR_GRIS_SURVOL, Color.BLACK);
        this.configurerSurvolBouton(this.btnRestart, Color.WHITE, ConstantesIHM.COULEUR_GRIS_SURVOL, Color.BLACK);
        this.configurerSurvolBouton(this.btnAnnuler, Color.WHITE, ConstantesIHM.COULEUR_GRIS_SURVOL, Color.BLACK);
        this.configurerSurvolBouton(this.btnAccueil, Color.WHITE, ConstantesIHM.COULEUR_GRIS_SURVOL, Color.BLACK);
        this.configurerSurvolBouton(this.btnValide,  ConstantesIHM.COULEUR_VERT_VALIDE, ConstantesIHM.COULEUR_VERT_VALIDE_SURVOL, Color.WHITE);

        this.btnBrouillon.addActionListener(this);
        this.btnBrouillon.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseEntered(MouseEvent e)
            {
                btnBrouillon.setCursor(new Cursor(Cursor.HAND_CURSOR));
                if (!PanelJeu.this.modeBrouillon)
                    btnBrouillon.setBackground(ConstantesIHM.COULEUR_GRIS_SURVOL);
            }

            @Override
            public void mouseExited(MouseEvent e)
            {
                btnBrouillon.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                btnBrouillon.setBackground(PanelJeu.this.modeBrouillon ? ConstantesIHM.COULEUR_BROUILLON_ACTIVE : Color.WHITE);
            }

            @Override
            public void mousePressed(MouseEvent e)
            {
                btnBrouillon.setBackground(Color.WHITE);
                btnBrouillon.setForeground(Color.BLACK);
            }
        });

        // Désélectionne la case active lors d'un clic en dehors de la grille
        MouseAdapter clicDansLeVide = new MouseAdapter()
        {
            @Override
            public void mousePressed(MouseEvent e)
            {
                PanelJeu.this.ligBlocSelect = -1;
                PanelJeu.this.colBlocSelect = -1;
                PanelJeu.this.ligCaseSelect = -1;
                PanelJeu.this.colCaseSelect = -1;
                PanelJeu.this.btnActif = null;
                PanelJeu.this.grpBtn.clearSelection();
                PanelJeu.this.majPlateau();
                PanelJeu.this.majBoutons();
            }
        };
        this.addMouseListener(clicDansLeVide);
        this.pnlCentre.addMouseListener(clicDansLeVide);

        // Associe le raccourci clavier Ctrl + Z au bouton Annuler
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "actionAnnuler");
        this.getActionMap().put("actionAnnuler", new AbstractAction()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                PanelJeu.this.btnAnnuler.doClick();
            }
        });
    }

    /**
     * Méthode utilitaire qui gère l'apparence et le curseur d'un bouton lors du survol et du clic.
     */
    private void configurerSurvolBouton(JButton bouton, Color couleurBase, Color couleurSurvol, Color couleurTexte)
    {
        bouton.addActionListener(this);
        bouton.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseEntered(MouseEvent e)
            {
                if (bouton.isEnabled())
                {
                    bouton.setBackground(couleurSurvol);
                    bouton.setForeground(couleurTexte);
                    bouton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                }
                else if (bouton.getParent() != null)
                {
                    bouton.getParent().setCursor(java.awt.dnd.DragSource.DefaultCopyNoDrop);
                }
            }

            @Override
            public void mouseExited(MouseEvent e)
            {
                bouton.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                if (bouton.getParent() != null)
                    bouton.getParent().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));

                if (bouton.isEnabled())
                {
                    bouton.setBackground(couleurBase);
                    bouton.setForeground(couleurTexte);
                }
            }

            @Override
            public void mousePressed(MouseEvent e)
            {
                if (bouton.isEnabled())
                {
                    bouton.setBackground(bouton == btnValide ? couleurSurvol : couleurBase);
                    bouton.setForeground(couleurTexte);
                }
            }
        });
    }

    /**
     * Méthode utilitaire qui construit la barre de menu supérieure et ses rubriques d'aide.
     */
    private void creerMenuBar()
    {
        UIManager.put("Menu.selectionBackground",     ConstantesIHM.COULEUR_BLEU_SURVOL);
        UIManager.put("Menu.selectionForeground",     Color.BLACK);
        UIManager.put("MenuItem.selectionBackground", ConstantesIHM.COULEUR_BLEU_SURVOL);
        UIManager.put("MenuItem.selectionForeground", Color.BLACK);
        UIManager.put("MenuItem.background",          Color.WHITE);

        this.barreMenu = new JMenuBar();
        this.barreMenu.setOpaque(true);
        this.barreMenu.setBackground(ConstantesIHM.COULEUR_FOND_MENUBAR);
        this.barreMenu.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ConstantesIHM.COULEUR_SEPARATEUR));

        JMenu menuAide = new JMenu("Aide");
        menuAide.setFont(new Font("Sans-Serif", Font.BOLD, 16));
        menuAide.setForeground(Color.BLACK);
        menuAide.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/aide.png", 20, 20)));
        menuAide.setIconTextGap(8);
        menuAide.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        menuAide.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPopupMenu popup = menuAide.getPopupMenu();
        popup.setBackground(Color.WHITE);
        popup.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ConstantesIHM.COULEUR_SEPARATEUR, 1),
            BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JButton btnCompris = new JButton("Compris !");
        btnCompris.setFont(new Font("Sans-Serif", Font.BOLD, 15));
        btnCompris.setBackground(ConstantesIHM.COULEUR_BLEU_LOGO);
        btnCompris.setForeground(Color.WHITE);
        btnCompris.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        btnCompris.setFocusPainted(false);
        btnCompris.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCompris.addActionListener(ae ->
        {
            Window w = SwingUtilities.getWindowAncestor(btnCompris);
            if (w != null) w.dispose();
        });
        btnCompris.addMouseListener(new MouseAdapter()
        {
            @Override public void mouseEntered(MouseEvent e)  { btnCompris.setBackground(ConstantesIHM.COULEUR_BLEU_SURVOL); }
            @Override public void mouseExited(MouseEvent e)   { btnCompris.setBackground(ConstantesIHM.COULEUR_BLEU_LOGO); }
            @Override public void mousePressed(MouseEvent e)  { btnCompris.setBackground(ConstantesIHM.COULEUR_PLACE); }
            @Override public void mouseReleased(MouseEvent e) { btnCompris.setBackground(ConstantesIHM.COULEUR_BLEU_LOGO); }
        });

        menuAide.add(this.creerItemAide("Règles du jeu", "Règles du Sudoku", "./images/icones/regles.png", btnCompris,
            "<html><body style='width: 410px; font-family: Sans-Serif; font-size: 13px; color: #222222;'>"
          + "<div style='font-size: 16px; font-weight: bold; color: #2563EB; margin-bottom: 8px;'>Bienvenue dans Sudoku !</div>"
          + "<p style='margin: 0 0 10px 0;'>Le but du jeu est de remplir la grille 9×9 en respectant ces règles :</p>"
          + "<div style='background-color: #F8FAFC; border: 1px solid #E2E8F0; padding: 8px 12px;'>"
          + "<p style='margin: 5px 0;'><b style='color: #2563EB;'>• Chiffres de 1 à 9 :</b> complétez chaque case avec un chiffre de 1 à 9.</p>"
          + "<p style='margin: 5px 0;'><b style='color: #2563EB;'>• Lignes :</b> chaque chiffre ne doit apparaître qu'une seule fois par ligne.</p>"
          + "<p style='margin: 5px 0;'><b style='color: #2563EB;'>• Colonnes :</b> chaque chiffre ne doit apparaître qu'une seule fois par colonne.</p>"
          + "<p style='margin: 5px 0;'><b style='color: #2563EB;'>• Blocs 3×3 :</b> chaque chiffre ne doit apparaître qu'une seule fois dans chacun des 9 blocs 3×3.</p>"
          + "</div>"
          + "<div style='margin-top: 10px; color: #555555; font-style: italic;'>Les chiffres en gras sont fixes et ne peuvent pas être modifiés. Utilisez le clic simple ou le glisser-déposer pour jouer.</div>"
          + "</body></html>"));

        menuAide.add(this.creerItemAide("Les Niveaux de Difficultés", "Niveaux de Difficulté", "./images/icones/difficulte.png", btnCompris,
            "<html><body style='width: 380px; font-family: Sans-Serif; font-size: 13px; color: #222222;'>"
          + "<div style='font-size: 16px; font-weight: bold; color: #2563EB; margin-bottom: 8px;'>Sudoku propose 3 niveaux de difficulté :</div>"
          + "<div style='background-color: #F8FAFC; border: 1px solid #E2E8F0; padding: 8px 12px;'>"
          + "<p style='margin: 6px 0;'><b style='color: #2E8B57;'>• FACILE :</b> 5 indices.</p>"
          + "<p style='margin: 6px 0;'><b style='color: #D97706;'>• MOYEN :</b> 3 indices.</p>"
          + "<p style='margin: 6px 0;'><b style='color: #DC2626;'>• DIFFICILE :</b> 1 indice.</p>"
          + "</div>"
          + "<div style='margin-top: 10px; color: #555555; font-style: italic;'>Plus la difficulté est élevée, moins de chiffres seront dévoilés au départ.</div>"
          + "</body></html>"));

        menuAide.add(this.creerItemAide("Utilisation des Outils", "Utilisation des Outils", "./images/icones/outils.png", btnCompris,
            "<html><body style='width: 420px; font-family: Sans-Serif; font-size: 13px; color: #222222;'>"
          + "<div style='font-size: 16px; font-weight: bold; color: #2563EB; margin-bottom: 8px;'>Outils à votre disposition en cours de partie :</div>"
          + "<div style='background-color: #F8FAFC; border: 1px solid #E2E8F0; padding: 8px 12px;'>"
          + "<p style='margin: 6px 0;'><b style='color: #1E293B;'>• GOMME :</b> efface le chiffre de la case sélectionnée.</p>"
          + "<p style='margin: 6px 0;'><b style='color: #D97706;'>• INDICE :</b> révèle une case correcte au hasard et la verrouille.</p>"
          + "<p style='margin: 6px 0;'><b style='color: #2E8B57;'>• VALIDER :</b> vérifie votre grille. Attention au nombre d'essais restants !</p>"
          + "<p style='margin: 6px 0;'><b style='color: #2563EB;'>• ANNULER :</b> annule votre dernier coup (chiffre placé, effacé ou échangé).</p>"
          + "</div></body></html>"));

        menuAide.add(this.creerItemAide("Le Mode Brouillon", "Le Mode Brouillon", "./images/icones/brouillon.png", btnCompris,
            "<html><body style='width: 430px; font-family: Sans-Serif; font-size: 13px; color: #222222;'>"
          + "<div style='font-size: 16px; font-weight: bold; color: #2563EB; margin-bottom: 8px;'>Le Mode Brouillon</div>"
          + "<p style='margin: 0 0 10px 0;'>Le Mode Brouillon vous permet de noter plusieurs candidats sur une case :</p>"
          + "<div style='background-color: #F8FAFC; border: 1px solid #E2E8F0; padding: 8px 12px;'>"
          + "<p style='margin: 6px 0;'><b style='color: #2563EB;'>1.</b> Activez le mode (le bouton devient bleu).</p>"
          + "<p style='margin: 6px 0;'><b style='color: #2563EB;'>2.</b> Sélectionnez un chiffre sur le pavé, puis cliquez sur une case vide (ou glissez-déposez directement le chiffre dessus).</p>"
          + "<p style='margin: 6px 0;'><b style='color: #2563EB;'>3.</b> Pour retirer une note, répétez l'opération avec le même chiffre.</p>"
          + "<p style='margin: 6px 0;'><b style='color: #2563EB;'>4.</b> Désactivez le mode pour reprendre la partie normalement.</p>"
          + "</div></body></html>"));

        menuAide.add(this.creerItemAide("Astuces & Raccourcis", "Astuces & Raccourcis", "./images/icones/indice.png", btnCompris,
            "<html><body style='width: 430px; font-family: Sans-Serif; font-size: 13px; color: #222222;'>"
          + "<div style='font-size: 16px; font-weight: bold; color: #2563EB; margin-bottom: 8px;'>Astuces pour jouer plus rapidement :</div>"
          + "<div style='background-color: #F8FAFC; border: 1px solid #E2E8F0; padding: 8px 12px;'>"
          + "<p style='margin: 6px 0;'><b style='color: #2563EB;'>• GLISSER-DÉPOSER :</b> maintenez le clic sur un chiffre du pavé et relâchez-le directement sur une case.</p>"
          + "<p style='margin: 6px 0;'><b style='color: #2563EB;'>• ANNULER (CTRL + Z) :</b> utilisez ce raccourci clavier pour revenir en arrière sans utiliser la souris.</p>"
          + "<p style='margin: 6px 0;'><b style='color: #2563EB;'>• ÉCHANGE :</b> cliquez sur deux chiffres déjà placés sur le plateau pour échanger leurs positions instantanément.</p>"
          + "</div></body></html>"));

        menuAide.addSeparator();

        menuAide.add(this.creerItemAide("À propos", "À propos de Sudoku", "./images/icones/a-propos.png", btnCompris,
            "<html><body style='width: 380px; font-family: Sans-Serif; font-size: 13px; color: #222222;'>"
          + "<div style='font-size: 17px; font-weight: bold; color: #2563EB;'>Sudoku <span style='font-size: 12px; color: #64748B;'>— Version 1.0</span></div>"
          + "<p style='margin: 8px 0 10px 0; color: #475569;'>Projet informatique développé par :</p>"
          + "<div style='background-color: #F8FAFC; border: 1px solid #E2E8F0; padding: 8px 12px;'>"
          + "<p style='margin: 5px 0;'><b>• Alexis COFFARD</b> (Interface Graphique &amp; Ergonomie)</p>"
          + "<p style='margin: 5px 0;'><b>• Timothé LARBI</b> (Moteur logique &amp; Métier)</p>"
          + "</div>"
          + "<div style='margin-top: 10px; color: #555555; font-style: italic;'>Merci d'avoir joué !</div>"
          + "</body></html>"));

        this.barreMenu.add(Box.createHorizontalGlue());
        this.barreMenu.add(menuAide);
        this.frame.setJMenuBar(this.barreMenu);
    }

    /**
     * Méthode utilitaire qui crée un élément de menu ouvrant une boîte de dialogue d'aide.
     */
    private JMenuItem creerItemAide(String libelleMenu, String titreFenetre, String cheminIcone, JButton btnCompris, String html)
    {
        JMenuItem item = new JMenuItem(libelleMenu);
        item.setFont(new Font("Sans-Serif", Font.PLAIN, 16));
        item.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        item.setIconTextGap(12);
        item.addActionListener(e -> JOptionPane.showOptionDialog(
            this.frame,
            new JLabel(html),
            titreFenetre,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            new ImageIcon(this.frame.creerImages(cheminIcone, 50, 50)),
            new Object[]{ btnCompris },
            btnCompris
        ));
        return item;
    }

    public void dessinerPlateau()
    {
        this.pnlPlateau.removeAll();
        this.pnlPlateau.setLayout(new GridLayout(3, 3));
        this.tabPnlCases          = new JPanel[3][3][3][3];
        this.tabBorduresNormales  = new Border[3][3][3][3];
        this.tabBorduresSelection = new Border[3][3][3][3];

        for (int lig = 0; lig < 3; lig++)
        {
            for (int col = 0; col < 3; col++)
            {
                JPanel pnlBloc = new JPanel(new GridLayout(3, 3));

                for (int lig2 = 0; lig2 < 3; lig2++)
                {
                    for (int col2 = 0; col2 < 3; col2++)
                    {
                        JPanel pnlCellule = new JPanel(new CardLayout());
                        pnlCellule.setBackground(Color.WHITE);

                        JPanel pnlBrouillon = new JPanel(new GridLayout(3, 3));
                        pnlBrouillon.setOpaque(false);
                        for (int valeurLabel = 1; valeurLabel <= 9; valeurLabel++)
                        {
                            JLabel lblNombre = new JLabel("", SwingConstants.CENTER);
                            lblNombre.setFont(new Font("Sans-Serif", Font.ITALIC, 15));
                            lblNombre.setForeground(ConstantesIHM.COULEUR_GRIS_BROUILLON);
                            pnlBrouillon.add(lblNombre);
                        }

                        JLabel lblNombre;
                        int valCase = this.ctrl.getNombre(lig, col, lig2, col2);

                        if (valCase != 0)
                        {
                            lblNombre = new JLabel(String.valueOf(valCase), SwingConstants.CENTER);
                            lblNombre.setFont(new Font("Sans-Serif", Font.BOLD, 24));
                        }
                        else
                        {
                            lblNombre = new JLabel("", SwingConstants.CENTER);
                            lblNombre.setFont(new Font("Sans-Serif", Font.ITALIC, 24));
                        }
                        lblNombre.setOpaque(false);

                        pnlCellule.add(lblNombre, "VALEUR");
                        pnlCellule.add(pnlBrouillon, "BROUILLON");

                        int ligGlob = lig * 3 + lig2;
                        int colGlob = col * 3 + col2;

                        Border bordureExterne = BorderFactory.createMatteBorder(
                            (ligGlob == 0) ? 3 : (lig2 == 0 ? 2 : 0),
                            (colGlob == 0) ? 3 : (col2 == 0 ? 2 : 0),
                            (ligGlob == 8) ? 3 : 0,
                            (colGlob == 8) ? 3 : 0,
                            Color.BLACK
                        );

                        Border bordureInterneGrille = BorderFactory.createMatteBorder(
                            0,
                            0,
                            (lig2 < 2) ? 1 : 0,
                            (col2 < 2) ? 1 : 0,
                            Color.LIGHT_GRAY
                        );

                        Border bordureBase = BorderFactory.createCompoundBorder(bordureExterne, bordureInterneGrille);

                        this.tabBorduresNormales[lig][col][lig2][col2]  = BorderFactory.createCompoundBorder(bordureBase, ConstantesIHM.BORDURE_INTERIEURE_VIDE);
                        this.tabBorduresSelection[lig][col][lig2][col2] = BorderFactory.createCompoundBorder(bordureBase, ConstantesIHM.BORDURE_INTERIEURE_SELECTION);
                        pnlCellule.setBorder(this.tabBorduresNormales[lig][col][lig2][col2]);

                        this.tabPnlCases[lig][col][lig2][col2] = pnlCellule;

                        pnlCellule.addMouseListener(new GereSouris(lig, col, lig2, col2));

                        GereDepot depot = new GereDepot(lig, col, lig2, col2);
                        pnlCellule.setTransferHandler(depot);
                        lblNombre.setTransferHandler(depot);

                        pnlBloc.add(pnlCellule);
                    }
                }
                this.pnlPlateau.add(pnlBloc);
            }
        }
    }

    public void dessinerBoutons()
    {
        this.pnlNbres.removeAll();
        this.grpBtn = new ButtonGroup();

        for (int valeurBouton = 1; valeurBouton <= 9; valeurBouton++)
        {
            JToggleButton btnTmp = new JToggleButton(String.valueOf(valeurBouton));
            btnTmp.setActionCommand(String.valueOf(valeurBouton));
            btnTmp.setBackground(Color.WHITE);
            btnTmp.setFont(new Font("Sans-Serif", Font.BOLD, 18));
            btnTmp.setPreferredSize(new Dimension(this.tailleBoutonPave, this.tailleBoutonPave));
            btnTmp.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
            btnTmp.setFocusPainted(false);

            btnTmp.setTransferHandler(new TransferHandler()
            {
                @Override
                public int getSourceActions(JComponent c)
                {
                    return TransferHandler.COPY;
                }

                @Override
                protected Transferable createTransferable(JComponent c)
                {
                    return new StringSelection(((JToggleButton) c).getActionCommand());
                }

                @Override
                protected void exportDone(JComponent source, Transferable data, int action)
                {
                    JToggleButton btn = (JToggleButton) source;
                    btn.getModel().setArmed(false);
                    btn.getModel().setPressed(false);

                    int val = Integer.parseInt(btn.getActionCommand());
                    if (PanelJeu.this.ctrl.estComplet(val))
                    {
                        btn.setBackground(ConstantesIHM.COULEUR_GRIS_PLACE);
                        btn.setForeground(ConstantesIHM.COULEUR_GRIS_PLACE_LABEL);
                        PanelJeu.this.grpBtn.clearSelection();
                    }
                    else if (btn == PanelJeu.this.btnActif)
                    {
                        btn.setBackground(ConstantesIHM.COULEUR_BLEU_LOGO);
                        btn.setForeground(Color.WHITE);
                    }
                    else
                    {
                        btn.setBackground(Color.WHITE);
                        btn.setForeground(ConstantesIHM.COULEUR_BLEU_LOGO);
                    }
                }
            });

            btnTmp.addMouseMotionListener(new MouseMotionAdapter()
            {
                @Override
                public void mouseDragged(MouseEvent e)
                {
                    JComponent composant = (JComponent) e.getSource();
                    composant.getTransferHandler().exportAsDrag(composant, e, TransferHandler.COPY);
                }
            });

            btnTmp.addMouseListener(new MouseAdapter()
            {
                @Override
                public void mouseEntered(MouseEvent e)
                {
                    int val = Integer.parseInt(btnTmp.getActionCommand());
                    if (PanelJeu.this.ctrl.estComplet(val))
                    {
                        btnTmp.setCursor(java.awt.dnd.DragSource.DefaultCopyNoDrop);
                    }
                    else
                    {
                        btnTmp.setCursor(new Cursor(Cursor.HAND_CURSOR));
                        if (!btnTmp.isSelected())
                        {
                            btnTmp.setBackground(ConstantesIHM.COULEUR_BLEU_SURVOL);
                            btnTmp.setForeground(ConstantesIHM.COULEUR_BLEU_LOGO);
                        }
                    }
                }

                @Override
                public void mouseExited(MouseEvent e)
                {
                    btnTmp.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                    if (btnTmp.getBackground() != ConstantesIHM.COULEUR_GRIS_PLACE && !btnTmp.isSelected())
                    {
                        btnTmp.setBackground(Color.WHITE);
                        btnTmp.setForeground(ConstantesIHM.COULEUR_BLEU_LOGO);
                    }
                }

                @Override
                public void mousePressed(MouseEvent e)
                {
                    int val = Integer.parseInt(btnTmp.getActionCommand());
                    if (!PanelJeu.this.ctrl.estComplet(val))
                    {
                        btnTmp.setBackground(ConstantesIHM.COULEUR_BLEU_LOGO);
                        btnTmp.setForeground(Color.WHITE);
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e)
                {
                    if (btnTmp.getBackground() != ConstantesIHM.COULEUR_GRIS_PLACE && !btnTmp.isSelected())
                    {
                        btnTmp.setBackground(Color.WHITE);
                        btnTmp.setForeground(ConstantesIHM.COULEUR_BLEU_LOGO);
                    }
                }
            });

            if (this.ctrl.estComplet(valeurBouton))
            {
                btnTmp.setForeground(ConstantesIHM.COULEUR_GRIS_PLACE_LABEL);
                btnTmp.setBackground(ConstantesIHM.COULEUR_GRIS_PLACE);
            }
            else
            {
                btnTmp.setForeground(ConstantesIHM.COULEUR_BLEU_LOGO);
                btnTmp.setBackground(Color.WHITE);
            }

            this.grpBtn.add(btnTmp);
            btnTmp.addActionListener(this);
            this.pnlNbres.add(btnTmp);
        }

        this.pnlNbres.revalidate();
        this.pnlNbres.repaint();

        this.majBoutons();
    }

    public void majPlateau()
    {
        for (int ligB = 0; ligB < 3; ligB++)
        {
            for (int colB = 0; colB < 3; colB++)
            {
                for (int ligC = 0; ligC < 3; ligC++)
                {
                    for (int colC = 0; colC < 3; colC++)
                    {
                        JLabel lbl = (JLabel) this.tabPnlCases[ligB][colB][ligC][colC].getComponent(0);
                        boolean estSelectionne = (ligB == this.ligBlocSelect && colB == this.colBlocSelect &&
                                                  ligC == this.ligCaseSelect && colC == this.colCaseSelect);

                        this.tabPnlCases[ligB][colB][ligC][colC].setBorder(
                            estSelectionne ? this.tabBorduresSelection[ligB][colB][ligC][colC]
                                           : this.tabBorduresNormales[ligB][colB][ligC][colC]
                        );

                        if (this.modeValidation)
                        {
                            if (this.ctrl.estCaseModifiable(ligB, colB, ligC, colC))
                            {
                                if (this.ctrl.estCaseValide(ligB, colB, ligC, colC))
                                {
                                    lbl.setForeground(ConstantesIHM.COULEUR_VERT_VALIDE);
                                }
                                else
                                {
                                    lbl.setForeground(ConstantesIHM.COULEUR_ROUGE_ERREUR);
                                }
                            }
                        }
                        else
                        {
                            lbl.setForeground(Color.BLACK);
                        }

                        this.tabPnlCases[ligB][colB][ligC][colC].setBackground(Color.WHITE);

                        CardLayout croupier = (CardLayout) this.tabPnlCases[ligB][colB][ligC][colC].getLayout();
                        int vraiChiffre = this.ctrl.getNombre(ligB, colB, ligC, colC);

                        if (vraiChiffre == 0)
                        {
                            lbl.setText("");
                            croupier.show(this.tabPnlCases[ligB][colB][ligC][colC], "BROUILLON");
                        }
                        else
                        {
                            lbl.setText(String.valueOf(vraiChiffre));

                            if (!this.ctrl.estCaseModifiable(ligB, colB, ligC, colC))
                            {
                                lbl.setFont(new Font("Sans-Serif", Font.BOLD, 24));
                            }
                            else
                            {
                                lbl.setFont(new Font("Sans-Serif", Font.ITALIC, 24));
                            }

                            croupier.show(this.tabPnlCases[ligB][colB][ligC][colC], "VALEUR");
                        }
                    }
                }
            }
        }

        this.btnAnnuler.setEnabled(this.ctrl.peutAnnuler());
        if (!this.btnAnnuler.isEnabled())
        {
            this.btnAnnuler.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            if (this.pnlBoutons != null && this.btnAnnuler.getMousePosition() != null)
                this.pnlBoutons.setCursor(java.awt.dnd.DragSource.DefaultCopyNoDrop);
        }

        this.repaint();
    }

    public void majBoutons()
    {
        if (this.grpBtn != null)
        {
            for (AbstractButton btn : Collections.list(this.grpBtn.getElements()))
            {
                int numero     = Integer.parseInt(btn.getActionCommand());
                int nbRestants = Math.max(0, 9 - this.ctrl.getNbOccurrences(numero));

                btn.setText("<html><div style='text-align:center;'>"
                          + "<div style='font-size:16px;'>" + numero + "</div>"
                          + "<div style='font-size:10px; color:#555555; margin-top:3px;'>" + nbRestants + "</div>"
                          + "</div></html>");

                if (this.ctrl.estComplet(numero))
                {
                    btn.setBackground(ConstantesIHM.COULEUR_GRIS_PLACE);
                    btn.setForeground(ConstantesIHM.COULEUR_GRIS_PLACE_LABEL);
                }
                else
                {
                    btn.setForeground(btn.isSelected() ? Color.WHITE : ConstantesIHM.COULEUR_BLEU_LOGO);
                    if (!btn.isSelected())
                    {
                        btn.setBackground(Color.WHITE);
                    }
                }
            }
        }
    }

    /**
     * Signale brièvement en rouge qu'un placement ou échange est interdit en Facile/Moyen.
     */
    private void flashCaseRefusee(int ligB, int colB, int ligC, int colC)
    {
        JPanel caseCible = this.tabPnlCases[ligB][colB][ligC][colC];
        caseCible.setBackground(ConstantesIHM.COULEUR_ROUGE_ERREUR);
        Timer timer = new Timer(250, evt -> this.majPlateau());
        timer.setRepeats(false);
        timer.start();
    }

    private void initBoutonIndice()
    {
        int difficulte = this.ctrl.getDifficulte();
        this.nbIndicesRestants = (difficulte == 0) ? 5 : (difficulte == 1 ? 3 : 1);
        this.btnIndice.setText("  " + this.nbIndicesRestants);
        this.btnIndice.setEnabled(this.nbIndicesRestants > 0);
    }

    private void initNbValidations()
    {
        this.nbValidationsRestantes = NB_VALIDATIONS_MAX;
        this.majAffichageValidation();
    }

    private void majAffichageValidation()
    {
        this.lblNbValidations.setText(String.valueOf(this.nbValidationsRestantes));
    }

    public void reset()
    {
        this.ligBlocSelect  = -1;
        this.colBlocSelect  = -1;
        this.ligCaseSelect  = -1;
        this.colCaseSelect  = -1;
        this.modeValidation = false;
        this.modeBrouillon  = false;
        this.tempsDebut     = System.currentTimeMillis();

        this.btnBrouillon.setBackground(Color.WHITE);
        this.btnActif = null;
        this.btnGomme.setEnabled(true);
        if (this.grpBtn != null)
            this.grpBtn.clearSelection();

        for (int ligB = 0; ligB < 3; ligB++)
        {
            for (int colB = 0; colB < 3; colB++)
            {
                for (int ligC = 0; ligC < 3; ligC++)
                {
                    for (int colC = 0; colC < 3; colC++)
                    {
                        JPanel pnlBrouillon = (JPanel) tabPnlCases[ligB][colB][ligC][colC].getComponent(1);
                        for (int i = 0; i < 9; i++)
                        {
                            ((JLabel) pnlBrouillon.getComponent(i)).setText("");
                        }

                        if (this.ctrl.estCaseModifiable(ligB, colB, ligC, colC))
                        {
                            JLabel lblContenu = (JLabel) tabPnlCases[ligB][colB][ligC][colC].getComponent(0);
                            String chiffreEfface = lblContenu.getText();

                            if (!chiffreEfface.equals("") && !chiffreEfface.equals("0"))
                            {
                                this.ctrl.effacerChiffre(ligB, colB, ligC, colC);
                                lblContenu.setText("");
                                lblContenu.setForeground(null);
                            }
                        }
                    }
                }
            }
        }

        this.ctrl.viderPile();
        this.majBoutons();
        this.majPlateau();
    }

    public void restart()
    {
        this.ctrl.resetJeu();

        this.ligBlocSelect  = -1;
        this.colBlocSelect  = -1;
        this.ligCaseSelect  = -1;
        this.colCaseSelect  = -1;
        this.modeValidation = false;
        this.modeBrouillon  = false;
        this.tempsDebut     = System.currentTimeMillis();

        this.btnBrouillon.setBackground(Color.WHITE);
        this.initBoutonIndice();
        this.initNbValidations();
        this.btnActif = null;
        this.grpBtn.clearSelection();
        this.btnGomme.setEnabled(true);

        this.dessinerPlateau();
        this.dessinerBoutons();
        this.majPlateau();
    }

    private class GereSouris extends MouseAdapter
    {
        private int ligBloc, colBloc, ligCase, colCase;

        public GereSouris(int lig, int col, int lig2, int col2)
        {
            this.ligBloc = lig;
            this.colBloc = col;
            this.ligCase = lig2;
            this.colCase = col2;
        }

        @Override
        public void mousePressed(MouseEvent e)
        {
            if (PanelJeu.this.ctrl.estGagne()) return;
            if (!PanelJeu.this.ctrl.estCaseModifiable(this.ligBloc, this.colBloc, this.ligCase, this.colCase)) return;

            // Effacement rapide par clic droit
            if (SwingUtilities.isRightMouseButton(e))
            {
                JLabel lblContenu = (JLabel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(0);
                String chiffreEfface = lblContenu.getText();

                if (!chiffreEfface.isEmpty() && !chiffreEfface.equals("0"))
                {
                    PanelJeu.this.ctrl.effacerChiffre(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
                    lblContenu.setText("");
                    lblContenu.setForeground(null);

                    PanelJeu.this.modeValidation = false;
                    PanelJeu.this.ligBlocSelect = -1;
                    PanelJeu.this.colBlocSelect = -1;
                    PanelJeu.this.ligCaseSelect = -1;
                    PanelJeu.this.colCaseSelect = -1;
                    PanelJeu.this.grpBtn.clearSelection();
                    PanelJeu.this.btnActif = null;
                    PanelJeu.this.majBoutons();
                    PanelJeu.this.majPlateau();
                }
                return;
            }

            if (!PanelJeu.this.modeBrouillon)
            {
                // Échange entre deux cases modifiables
                if (PanelJeu.this.ligBlocSelect != -1 && PanelJeu.this.btnActif == null)
                {
                    int valPremiereCase = PanelJeu.this.ctrl.getNombre(PanelJeu.this.ligBlocSelect, PanelJeu.this.colBlocSelect, PanelJeu.this.ligCaseSelect, PanelJeu.this.colCaseSelect);
                    boolean sourceModifiable = PanelJeu.this.ctrl.estCaseModifiable(PanelJeu.this.ligBlocSelect, PanelJeu.this.colBlocSelect, PanelJeu.this.ligCaseSelect, PanelJeu.this.colCaseSelect);

                    if (valPremiereCase != 0 && sourceModifiable &&
                        (PanelJeu.this.ligBlocSelect != this.ligBloc || PanelJeu.this.colBlocSelect != this.colBloc || PanelJeu.this.ligCaseSelect != this.ligCase || PanelJeu.this.colCaseSelect != this.colCase))
                    {
                        if (!PanelJeu.this.ctrl.echangerNbr(PanelJeu.this.ligBlocSelect, PanelJeu.this.colBlocSelect, PanelJeu.this.ligCaseSelect, PanelJeu.this.colCaseSelect, this.ligBloc, this.colBloc, this.ligCase, this.colCase))
                        {
                            PanelJeu.this.flashCaseRefusee(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
                            return;
                        }

                        PanelJeu.this.modeValidation = false;
                        PanelJeu.this.ligBlocSelect = -1;
                        PanelJeu.this.colBlocSelect = -1;
                        PanelJeu.this.ligCaseSelect = -1;
                        PanelJeu.this.colCaseSelect = -1;

                        PanelJeu.this.majPlateau();
                        PanelJeu.this.majBoutons();
                        return;
                    }
                }

                if (PanelJeu.this.ligBlocSelect == this.ligBloc && PanelJeu.this.colBlocSelect == this.colBloc &&
                    PanelJeu.this.ligCaseSelect == this.ligCase && PanelJeu.this.colCaseSelect == this.colCase)
                {
                    PanelJeu.this.ligBlocSelect = -1;
                    PanelJeu.this.colBlocSelect = -1;
                    PanelJeu.this.ligCaseSelect = -1;
                    PanelJeu.this.colCaseSelect = -1;
                }
                else
                {
                    PanelJeu.this.ligBlocSelect = this.ligBloc;
                    PanelJeu.this.colBlocSelect = this.colBloc;
                    PanelJeu.this.ligCaseSelect = this.ligCase;
                    PanelJeu.this.colCaseSelect = this.colCase;
                }

                if (PanelJeu.this.btnActif != null && PanelJeu.this.ctrl.getNombre(this.ligBloc, this.colBloc, this.ligCase, this.colCase) == 0)
                {
                    int valeur = Integer.parseInt(PanelJeu.this.btnActif.getActionCommand());

                    if (!PanelJeu.this.ctrl.setNbrCase(this.ligBloc, this.colBloc, this.ligCase, this.colCase, valeur))
                    {
                        PanelJeu.this.ligBlocSelect = -1;
                        PanelJeu.this.colBlocSelect = -1;
                        PanelJeu.this.ligCaseSelect = -1;
                        PanelJeu.this.colCaseSelect = -1;
                        PanelJeu.this.flashCaseRefusee(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
                        return;
                    }

                    JLabel lblContenu = (JLabel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(0);
                    lblContenu.setForeground(Color.BLACK);

                    PanelJeu.this.grpBtn.clearSelection();
                    PanelJeu.this.btnActif = null;
                    PanelJeu.this.majBoutons();

                    PanelJeu.this.ligBlocSelect = -1;
                    PanelJeu.this.colBlocSelect = -1;
                    PanelJeu.this.ligCaseSelect = -1;
                    PanelJeu.this.colCaseSelect = -1;
                    PanelJeu.this.modeValidation = false;
                }

                PanelJeu.this.majPlateau();
            }
            else
            {
                if (PanelJeu.this.btnActif != null && PanelJeu.this.ctrl.getNombre(this.ligBloc, this.colBloc, this.ligCase, this.colCase) == 0)
                {
                    int valeur = Integer.parseInt(PanelJeu.this.btnActif.getActionCommand());

                    JPanel pnlBrouillon = (JPanel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(1);
                    JLabel lblPetitNum = (JLabel) pnlBrouillon.getComponent(valeur - 1);

                    lblPetitNum.setText(lblPetitNum.getText().isEmpty() ? String.valueOf(valeur) : "");
                }

                PanelJeu.this.majPlateau();
            }
        }

        @Override
        public void mouseEntered(MouseEvent e)
        {
            if (PanelJeu.this.ctrl.estGagne()) return;

            if (!PanelJeu.this.ctrl.estCaseModifiable(this.ligBloc, this.colBloc, this.ligCase, this.colCase))
            {
                PanelJeu.this.tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setCursor(java.awt.dnd.DragSource.DefaultCopyNoDrop);
                return;
            }

            PanelJeu.this.tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setCursor(new Cursor(Cursor.HAND_CURSOR));
            if (PanelJeu.this.ligBlocSelect != this.ligBloc || PanelJeu.this.colBlocSelect != this.colBloc ||
                PanelJeu.this.ligCaseSelect != this.ligCase || PanelJeu.this.colCaseSelect != this.colCase)
            {
                PanelJeu.this.tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setBackground(ConstantesIHM.COULEUR_BLEU_SURVOL);
            }
        }

        @Override
        public void mouseExited(MouseEvent e)
        {
            if (PanelJeu.this.ctrl.estGagne()) return;

            PanelJeu.this.tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            if (!PanelJeu.this.ctrl.estCaseModifiable(this.ligBloc, this.colBloc, this.ligCase, this.colCase)) return;

            if (PanelJeu.this.ligBlocSelect != this.ligBloc || PanelJeu.this.colBlocSelect != this.colBloc ||
                PanelJeu.this.ligCaseSelect != this.ligCase || PanelJeu.this.colCaseSelect != this.colCase)
            {
                PanelJeu.this.tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setBackground(Color.WHITE);
            }
        }
    }

    private class GereDepot extends TransferHandler
    {
        private int ligBloc, colBloc, ligCase, colCase;

        public GereDepot(int lig, int col, int lig2, int col2)
        {
            this.ligBloc = lig;
            this.colBloc = col;
            this.ligCase = lig2;
            this.colCase = col2;
        }

        @Override
        public boolean canImport(TransferSupport support)
        {
            if (!support.isDrop() || !support.isDataFlavorSupported(DataFlavor.stringFlavor))
            {
                return false;
            }
            return PanelJeu.this.ctrl.estCaseModifiable(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
        }

        @Override
        public boolean importData(TransferSupport support)
        {
            if (!canImport(support) || PanelJeu.this.ctrl.estGagne())
            {
                return false;
            }

            try
            {
                String donnees = (String) support.getTransferable().getTransferData(DataFlavor.stringFlavor);
                int valeurAjoutee = Integer.parseInt(donnees);

                if (PanelJeu.this.ctrl.estComplet(valeurAjoutee))
                {
                    return false;
                }

                if (PanelJeu.this.modeBrouillon)
                {
                    if (PanelJeu.this.ctrl.getNombre(this.ligBloc, this.colBloc, this.ligCase, this.colCase) != 0)
                    {
                        return false;
                    }

                    JPanel pnlBrouillon = (JPanel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(1);
                    JLabel lblPetitNum = (JLabel) pnlBrouillon.getComponent(valeurAjoutee - 1);

                    lblPetitNum.setText(lblPetitNum.getText().isEmpty() ? String.valueOf(valeurAjoutee) : "");

                    PanelJeu.this.majPlateau();
                    return true;
                }

                if (!PanelJeu.this.ctrl.setNbrCase(this.ligBloc, this.colBloc, this.ligCase, this.colCase, valeurAjoutee))
                {
                    PanelJeu.this.flashCaseRefusee(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
                    return false;
                }

                JLabel lblContenu = (JLabel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(0);
                lblContenu.setForeground(Color.BLACK);

                if (PanelJeu.this.grpBtn != null)
                {
                    PanelJeu.this.grpBtn.clearSelection();
                }

                PanelJeu.this.ligBlocSelect  = -1;
                PanelJeu.this.colBlocSelect  = -1;
                PanelJeu.this.ligCaseSelect  = -1;
                PanelJeu.this.colCaseSelect  = -1;
                PanelJeu.this.modeValidation = false;
                PanelJeu.this.btnActif       = null;

                PanelJeu.this.majBoutons();
                PanelJeu.this.majPlateau();

                return true;
            }
            catch (Exception e)
            {
                e.printStackTrace();
                return false;
            }
        }
    }
}