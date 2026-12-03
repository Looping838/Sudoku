package ihm;

import controleur.Controleur;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.util.Collections;
import javax.swing.*;
import javax.swing.border.Border;

/**
 * Panneau principal de jeu affichant la grille 9x9 de Sudoku, le pavé numérique,
 * les outils (gomme, indice, brouillon), la barre de menu d'aide et les contrôles de partie.
 *
 * @author Alexis COFFARD
 * @author Timothé LARBI
 * @version 1.0
 */
public class PanelJeu extends JPanel implements ActionListener
{
    /*-------------------------------*/
    /*          Constantes           */
    /*-------------------------------*/

    /** Nombre maximal d'essais de validation autorisés par partie */
    private static final int NB_VALIDATIONS_MAX = 3;

    /*-------------------------------*/
    /*           Attributs           */
    /*-------------------------------*/

    /** Référence vers le contrôleur de l'application */
    private Controleur     ctrl;

    /** Référence vers la fenêtre principale */
    private FrameJeu       frame;

    /** Indice de ce panneau dans {@link FrameJeu} (2) */
    private int            indice;

    /** Dimensions complètes de l'écran utilisateur */
    private Dimension      tailleEcran;

    /** Dimension carrée du plateau 9x9 en pixels (proportionnelle à la hauteur d'écran) */
    private int            taillePlateau;

    /** Dimension carrée d'un bouton du pavé numérique en pixels */
    private int            tailleBoutonPave;

    /** Largeur totale des boutons d'outils alignés sous le pavé numérique */
    private int            tailleBoutonOutil;

    /** Matrice 4D [ligBloc][colBloc][ligCase][colCase] des panneaux représentant les 81 cases */
    private JPanel[][][][] tabPnlCases;

    /** Bordures standard des 81 cases lorsqu'elles ne sont pas sélectionnées */
    private Border[][][][] tabBorduresNormales;

    /** Bordures avec encadrement orange des 81 cases lorsqu'elles sont sélectionnées */
    private Border[][][][] tabBorduresSelection;

    /** Indice de ligne interne de la case actuellement sélectionnée (-1 si aucune) */
    private int            ligCaseSelect;

    /** Indice de colonne interne de la case actuellement sélectionnée (-1 si aucune) */
    private int            colCaseSelect;

    /** Indice de ligne du bloc de la case actuellement sélectionnée (-1 si aucune) */
    private int            ligBlocSelect;

    /** Indice de colonne du bloc de la case actuellement sélectionnée (-1 si aucune) */
    private int            colBlocSelect;

    /** Conteneur supérieur accueillant le bandeau des validations restantes */
    private JPanel         pnlHaut;

    /** Conteneur central regroupant le plateau et la colonne de droite */
    private JPanel         pnlCentre;

    /** Conteneur inférieur accueillant le séparateur et la barre de boutons */
    private JPanel         pnlBas;

    /** Bandeau centré affichant le compteur d'essais de validation */
    private JPanel         pnlBandeau;

    /** Conteneur principal de la grille 3x3 de blocs */
    private JPanel         pnlPlateau;

    /** Pavé numérique 3x3 contenant les boutons de 1 à 9 */
    private JPanel         pnlNbres;

    /** Barre inférieure regroupant Valider, Réinitialiser, Recommencer, Annuler et Accueil */
    private JPanel         pnlBoutons;

    /** Conteneur regroupant la gomme, l'indice et le mode brouillon */
    private JPanel         pnlOutils;

    /** Colonne droite superposant le pavé numérique et les outils */
    private JPanel         pnlColonneDroite;

    /** Trait séparateur horizontal au-dessus de la barre d'actions inférieure */
    private JSeparator     separateurBas;

    /** Libellé introduisant le compteur de validations restantes */
    private JLabel         lblValidation;

    /** Label affichant le nombre de validations restantes accompagné d'une icône cœur */
    private JLabel         lblNbValidations;

    /** Bouton déclenchant la vérification de la grille */
    private JButton        btnValide;

    /** Bouton effaçant toutes les saisies du joueur sur la grille courante */
    private JButton        btnReset;

    /** Bouton générant une nouvelle grille de même difficulté */
    private JButton        btnRestart;

    /** Bouton permettant de retourner à l'écran d'accueil */
    private JButton        btnAccueil;

    /** Bouton annulant le dernier coup joué */
    private JButton        btnAnnuler;

    /** Outil permettant d'effacer le chiffre de la case sélectionnée */
    private JButton        btnGomme;

    /** Outil révélant une case juste au hasard */
    private JButton        btnIndice;

    /** Bouton à bascule activant ou désactivant l'annotation de candidats */
    private JButton        btnBrouillon;

    /** Groupe exclusif garantissant qu'un seul bouton du pavé numérique est sélectionné à la fois */
    private ButtonGroup    grpBtn;

    /** Bouton du pavé numérique actuellement actif ({@code null} si aucun) */
    private JToggleButton  btnActif;

    /** Barre de menu supérieure contenant les rubriques d'aide */
    private JMenuBar       barreMenu;

    /** Indique si la coloration de validation (vert/rouge) est actuellement affichée */
    private boolean        modeValidation = false;

    /** Indique si le mode brouillon est activé */
    private boolean        modeBrouillon  = false;

    /** Nombre d'indices encore disponibles dans la partie */
    private int            nbIndicesRestants;

    /** Nombre d'essais de validation encore disponibles dans la partie */
    private int            nbValidationsRestantes;

    /** Horodatage du début de la partie en millisecondes */
    private long           tempsDebut;

    /*-------------------------------*/
    /*         Constructeur          */
    /*-------------------------------*/

    /**
     * Construit l'interface complète d'une partie de Sudoku en cours.
     *
     * @param ctrl   Référence vers le contrôleur
     * @param frame  Référence vers la fenêtre principale
     * @param indice Indice du panneau dans {@link FrameJeu}
     */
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

    /*-------------------------------*/
    /*            Getters            */
    /*-------------------------------*/

    /**
     * Retourne le nombre d'essais de validation encore disponibles.
     *
     * @return Entier compris entre 0 et {@code NB_VALIDATIONS_MAX}
     */
    public int getNbValidationsRestantes() { return this.nbValidationsRestantes; }

    /**
     * Calcule et formate le temps écoulé depuis le lancement de la partie.
     *
     * @return Chaîne formatée sous la forme {@code "Temps total : mm:ss "}
     */
    public String getTempsEcoule()
    {
        long tempsTotalSecondes = (System.currentTimeMillis() - this.tempsDebut) / 1000;
        return String.format("Temps total : %02d:%02d ", tempsTotalSecondes / 60, tempsTotalSecondes % 60);
    }

    /*-------------------------------*/
    /*    Méthodes événementielles   */
    /*-------------------------------*/

    /**
     * Traite les clics sur le pavé numérique, les outils (gomme, indice, brouillon)
     * et les boutons de gestion de partie.
     *
     * @param e Événement d'action déclenché
     */
    @Override
    public void actionPerformed(ActionEvent e)
    {
        // 1. Sélection ou désélection d'un chiffre du pavé numérique (1 à 9)
        if (e.getSource() instanceof JToggleButton btnClique)
        {
            int valCliquee = Integer.parseInt(btnClique.getActionCommand());

            // Empêche de sélectionner un chiffre déjà posé 9 fois sur le plateau
            if (this.ctrl.estComplet(valCliquee))
            {
                this.grpBtn.clearSelection();
                return;
            }

            // Re-cliquer sur le bouton déjà actif le désélectionne
            if (this.btnActif == btnClique)
            {
                this.grpBtn.clearSelection();
                this.btnActif = null;
            }
            else
            {
                this.btnActif = btnClique;
            }

            // Mise à jour visuelle (bleu actif / blanc inactif) des boutons non complets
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

        // 2. Outil Gomme : efface la case actuellement sélectionnée si elle est modifiable
        if (e.getSource() == this.btnGomme)
        {
            if (this.ligBlocSelect != -1 && this.colBlocSelect != -1 && this.ligCaseSelect != -1 && this.colCaseSelect != -1)
            {
                JLabel lblContenu    = (JLabel) this.tabPnlCases[this.ligBlocSelect][this.colBlocSelect][this.ligCaseSelect][this.colCaseSelect].getComponent(0);
                String chiffreEfface = lblContenu.getText();

                if (this.ctrl.estCaseModifiable(this.ligBlocSelect, this.colBlocSelect, this.ligCaseSelect, this.colCaseSelect))
                {
                    this.ctrl.effacerChiffre(this.ligBlocSelect, this.colBlocSelect, this.ligCaseSelect, this.colCaseSelect);
                    lblContenu.setText("");
                    lblContenu.setForeground(null);

                    // Réactive la couleur blanche du bouton du pavé si le chiffre n'est plus complet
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
                this.ligBlocSelect  = -1;
                this.colBlocSelect  = -1;
                this.ligCaseSelect  = -1;
                this.colCaseSelect  = -1;
                this.majBoutons();
                this.majPlateau();
            }
        }

        // 3. Outil Indice : décrémente le quota et verrouille une case juste au hasard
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

                this.ligCaseSelect  = -1;
                this.colCaseSelect  = -1;
                this.ligBlocSelect  = -1;
                this.colBlocSelect  = -1;
                this.modeValidation = false;

                this.majPlateau();
                this.majBoutons();
            }
        }

        // 4. Mode Brouillon : bascule entre la saisie normale et l'annotation de candidats
        if (e.getSource() == this.btnBrouillon)
        {
            this.modeBrouillon = !this.modeBrouillon;
            this.ligBlocSelect = -1;
            this.colBlocSelect = -1;
            this.ligCaseSelect = -1;
            this.colCaseSelect = -1;

            this.btnBrouillon.setBackground(this.modeBrouillon ? ConstantesIHM.COULEUR_BROUILLON_ACTIVE : Color.WHITE);
            this.majPlateau();
        }

        // 5. Bouton Valider : active la coloration vert/rouge et vérifie la victoire ou la défaite
        if (e.getSource() == this.btnValide)
        {
            this.modeValidation = true;
            this.ligBlocSelect  = -1;
            this.colBlocSelect  = -1;
            this.ligCaseSelect  = -1;
            this.colCaseSelect  = -1;
            this.majPlateau();

            if (!this.ctrl.estGagne())
            {
                this.nbValidationsRestantes--;
                this.majAffichageValidation();

                // Plus aucune tentative restante : bascule vers l'écran de défaite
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
                // Grille résolue : verrouille les contrôles et affiche l'écran de victoire
                this.btnGomme.setEnabled(false);
                for (AbstractButton btn : Collections.list(this.grpBtn.getElements()))
                    btn.setEnabled(false);

                this.cacherMenuBar(false);
                this.frame.afficherPanelResultat(true, this.getTempsEcoule());
            }
        }

        // 6. Contrôles de partie : Réinitialiser, Recommencer, Annuler, Accueil
        if (e.getSource() == this.btnReset)   this.reset();
        if (e.getSource() == this.btnRestart) this.restart();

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

    /**
     * Affiche ou masque la barre de menu supérieure.
     *
     * @param estVisible {@code true} pour afficher, {@code false} pour masquer
     */
    public void cacherMenuBar(boolean estVisible)
    {
        this.barreMenu.setVisible(estVisible);
    }

    /**
     * Instancie et dimensionne l'ensemble des panneaux, boutons et labels du jeu.
     */
    private void creerComposants()
    {
        this.tailleEcran       = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        this.taillePlateau     = (int) (this.tailleEcran.height * 0.55);
        this.tailleBoutonPave  = (int) (this.taillePlateau * 0.15);
        this.tailleBoutonOutil = (this.tailleBoutonPave * 3) + 20;

        this.tabPnlCases       = new JPanel[3][3][3][3];
        this.ligCaseSelect     = -1;
        this.colCaseSelect     = -1;
        this.ligBlocSelect     = -1;
        this.colBlocSelect     = -1;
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
        this.btnValide.setPreferredSize(new Dimension(this.tailleEcran.width / 6, 50));
        this.btnValide.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/valide.png", 30, 30)));
        this.btnValide.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnValide.setFocusPainted(false);

        this.btnReset          = new JButton("  Réinitialiser le plateau");
        this.btnReset.setBackground(Color.WHITE);
        this.btnReset.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnReset.setPreferredSize(new Dimension(this.tailleEcran.width / 6, 50));
        this.btnReset.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/reset.png", 30, 25)));
        this.btnReset.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnReset.setFocusPainted(false);

        this.btnRestart        = new JButton("  Recommencer une partie");
        this.btnRestart.setBackground(Color.WHITE);
        this.btnRestart.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnRestart.setPreferredSize(new Dimension(this.tailleEcran.width / 6, 50));
        this.btnRestart.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/restart.png", 35, 35)));
        this.btnRestart.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnRestart.setFocusPainted(false);

        this.btnAnnuler        = new JButton("  Annuler");
        this.btnAnnuler.setBackground(Color.WHITE);
        this.btnAnnuler.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnAnnuler.setPreferredSize(new Dimension(this.tailleEcran.width / 6, 50));
        this.btnAnnuler.setIcon(new ImageIcon(this.frame.creerImages("./images/icones/annuler.png", 30, 25)));
        this.btnAnnuler.setBorder(BorderFactory.createCompoundBorder(ConstantesIHM.RELIEF, ConstantesIHM.MARGE));
        this.btnAnnuler.setFocusPainted(false);
        this.btnAnnuler.setEnabled(false);

        this.btnAccueil        = new JButton("  Retourner à l'accueil");
        this.btnAccueil.setBackground(Color.WHITE);
        this.btnAccueil.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        this.btnAccueil.setPreferredSize(new Dimension(this.tailleEcran.width / 6, 50));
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

    /**
     * Assemble les sous-panneaux dans la structure {@link BorderLayout} principale.
     */
    private void positionnerComposants()
    {
        this.creerMenuBar();

        this.pnlBoutons.add(this.btnValide);
        this.pnlBoutons.add(this.btnReset);
        this.pnlBoutons.add(this.btnRestart);
        this.pnlBoutons.add(this.btnAnnuler);
        this.pnlBoutons.add(this.btnAccueil);

        this.pnlBandeau.add(this.lblValidation);
        this.pnlBandeau.add(this.lblNbValidations);
        this.pnlHaut.add(this.pnlBandeau, BorderLayout.CENTER);

        GridBagConstraints gbcOutils = new GridBagConstraints();
        gbcOutils.fill      = GridBagConstraints.BOTH;
        gbcOutils.gridx     = 0;
        gbcOutils.gridy     = 0;
        gbcOutils.gridwidth = 1;
        gbcOutils.insets    = new Insets(15, 0, 0, 5);
        this.pnlOutils.add(this.btnGomme, gbcOutils);

        gbcOutils.gridx  = 1;
        gbcOutils.insets = new Insets(15, 5, 0, 0);
        this.pnlOutils.add(this.btnIndice, gbcOutils);

        gbcOutils.gridx     = 0;
        gbcOutils.gridy     = 1;
        gbcOutils.gridwidth = 2;
        gbcOutils.insets    = new Insets(10, 0, 0, 0);
        this.pnlOutils.add(this.btnBrouillon, gbcOutils);

        GridBagConstraints gbcDroite = new GridBagConstraints();
        gbcDroite.gridx = 0;
        gbcDroite.gridy = 0;
        this.pnlColonneDroite.add(this.pnlNbres, gbcDroite);

        gbcDroite.gridy  = 1;
        gbcDroite.insets = new Insets(38, 0, 0, 0);
        this.pnlColonneDroite.add(this.pnlOutils, gbcDroite);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.gridx  = 0;
        gbc.gridy  = 0;
        gbc.insets = new Insets(0, 0, 0, 100);
        this.pnlCentre.add(this.pnlPlateau, gbc);

        gbc.gridx  = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        this.pnlCentre.add(this.pnlColonneDroite, gbc);

        this.pnlBas.add(this.separateurBas, BorderLayout.NORTH);
        this.pnlBas.add(this.pnlBoutons, BorderLayout.CENTER);

        this.add(this.pnlHaut, BorderLayout.NORTH);
        this.add(this.pnlCentre, BorderLayout.CENTER);
        this.add(this.pnlBas, BorderLayout.SOUTH);
    }

    /**
     * Attache les écouteurs sur les boutons, le fond vide (désélection) et le raccourci {@code Ctrl + Z}.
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
            @Override public void mouseEntered(MouseEvent e) { btnBrouillon.setCursor(new Cursor(Cursor.HAND_CURSOR)); if (!modeBrouillon) btnBrouillon.setBackground(ConstantesIHM.COULEUR_GRIS_SURVOL); }
            @Override public void mouseExited(MouseEvent e)  { btnBrouillon.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); btnBrouillon.setBackground(modeBrouillon ? ConstantesIHM.COULEUR_BROUILLON_ACTIVE : Color.WHITE); }
            @Override public void mousePressed(MouseEvent e) { btnBrouillon.setBackground(Color.WHITE); btnBrouillon.setForeground(Color.BLACK); }
        });

        // Cliquer en dehors du plateau ou du pavé annule la sélection en cours
        MouseAdapter clicDansLeVide = new MouseAdapter()
        {
            @Override
            public void mousePressed(MouseEvent e)
            {
                ligBlocSelect = -1; colBlocSelect = -1;
                ligCaseSelect = -1; colCaseSelect = -1;
                btnActif      = null;
                grpBtn.clearSelection();
                majPlateau();
                majBoutons();
            }
        };
        this.addMouseListener(clicDansLeVide);
        this.pnlCentre.addMouseListener(clicDansLeVide);

        // Association du raccourci clavier Ctrl + Z au bouton Annuler
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "actionAnnuler");
        this.getActionMap().put("actionAnnuler", new AbstractAction()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                btnAnnuler.doClick();
            }
        });
    }

    /**
     * Configure les couleurs de survol et le curseur (main ou sens interdit si désactivé) d'un bouton.
     *
     * @param bouton        Bouton cible
     * @param couleurBase   Couleur de repos
     * @param couleurSurvol Couleur de survol
     * @param couleurTexte  Couleur du texte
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
     * Construit la barre de menu supérieure contenant les fenêtres modales d'aide.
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
        btnCompris.addActionListener(ae -> { Window w = SwingUtilities.getWindowAncestor(btnCompris); if (w != null) w.dispose(); });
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
     * Crée un élément du menu Aide ouvrant une fenêtre d'information modale.
     *
     * @param libelleMenu  Intitulé affiché dans le menu déroulant
     * @param titreFenetre Titre de la boîte de dialogue
     * @param cheminIcone  Chemin relatif vers l'icône de la boîte de dialogue
     * @param btnCompris   Bouton de fermeture de la fenêtre
     * @param html         Contenu HTML formaté de l'aide
     * @return Élément de menu configuré
     */
    private JMenuItem creerItemAide(String libelleMenu, String titreFenetre, String cheminIcone, JButton btnCompris, String html)
    {
        JMenuItem item = new JMenuItem(libelleMenu);
        item.setFont(new Font("Sans-Serif", Font.PLAIN, 16));
        item.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        item.setIconTextGap(12);
        item.addActionListener(e -> JOptionPane.showOptionDialog(
            this.frame, new JLabel(html), titreFenetre, JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            new ImageIcon(this.frame.creerImages(cheminIcone, 50, 50)), new Object[]{ btnCompris }, btnCompris
        ));
        return item;
    }

    /**
     * Construit graphiquement les 9 blocs 3x3 et les 81 cellules avec leur double vue {@link CardLayout}.
     */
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
                        // Chaque cellule possède un CardLayout basculant entre "VALEUR" et "BROUILLON"
                        JPanel pnlCellule = new JPanel(new CardLayout());
                        pnlCellule.setBackground(Color.WHITE);

                        // Vue "BROUILLON" : mini-grille 3x3 accueillant les candidats de 1 à 9
                        JPanel pnlBrouillon = new JPanel(new GridLayout(3, 3));
                        pnlBrouillon.setOpaque(false);
                        for (int valeurLabel = 1; valeurLabel <= 9; valeurLabel++)
                        {
                            JLabel lblNombre = new JLabel("", SwingConstants.CENTER);
                            lblNombre.setFont(new Font("Sans-Serif", Font.ITALIC, 15));
                            lblNombre.setForeground(ConstantesIHM.COULEUR_GRIS_BROUILLON);
                            pnlBrouillon.add(lblNombre);
                        }

                        // Vue "VALEUR" : gras pour les chiffres initiaux verrouillés, italique pour les saisies joueur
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

                        // Calcul des bordures épaisses (contours de grille/blocs) et fines (entre cases internes)
                        int ligGlob = lig * 3 + lig2;
                        int colGlob = col * 3 + col2;

                        Border bordureExterne = BorderFactory.createMatteBorder(
                            (ligGlob == 0) ? 3 : (lig2 == 0 ? 2 : 0),
                            (colGlob == 0) ? 3 : (col2 == 0 ? 2 : 0),
                            (ligGlob == 8) ? 3 : 0,
                            (colGlob == 8) ? 3 : 0,
                            Color.BLACK
                        );
                        Border bordureInterneGrille = BorderFactory.createMatteBorder(0, 0, (lig2 < 2) ? 1 : 0, (col2 < 2) ? 1 : 0, Color.LIGHT_GRAY);
                        Border bordureBase          = BorderFactory.createCompoundBorder(bordureExterne, bordureInterneGrille);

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

    /**
     * Crée les 9 boutons du pavé numérique et active le glisser-déposer vers les cases.
     */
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

            // Gestionnaire de glisser-déposer exportant la valeur numérique du bouton
            btnTmp.setTransferHandler(new TransferHandler()
            {
                @Override public int getSourceActions(JComponent c) { return TransferHandler.COPY; }
                @Override protected Transferable createTransferable(JComponent c) { return new StringSelection(((JToggleButton) c).getActionCommand()); }

                @Override
                protected void exportDone(JComponent source, Transferable data, int action)
                {
                    JToggleButton btn = (JToggleButton) source;
                    btn.getModel().setArmed(false);
                    btn.getModel().setPressed(false);

                    int val = Integer.parseInt(btn.getActionCommand());
                    if (ctrl.estComplet(val))
                    {
                        btn.setBackground(ConstantesIHM.COULEUR_GRIS_PLACE);
                        btn.setForeground(ConstantesIHM.COULEUR_GRIS_PLACE_LABEL);
                        grpBtn.clearSelection();
                    }
                    else if (btn == btnActif)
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
                    if (ctrl.estComplet(val))
                        btnTmp.setCursor(java.awt.dnd.DragSource.DefaultCopyNoDrop);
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
                    if (!ctrl.estComplet(val))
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

            boolean estDejaComplet = this.ctrl.estComplet(valeurBouton);
            btnTmp.setForeground(estDejaComplet ? ConstantesIHM.COULEUR_GRIS_PLACE_LABEL : ConstantesIHM.COULEUR_BLEU_LOGO);
            btnTmp.setBackground(estDejaComplet ? ConstantesIHM.COULEUR_GRIS_PLACE       : Color.WHITE);

            this.grpBtn.add(btnTmp);
            btnTmp.addActionListener(this);
            this.pnlNbres.add(btnTmp);
        }

        this.pnlNbres.revalidate();
        this.pnlNbres.repaint();
        this.majBoutons();
    }

    /**
     * Synchronise les 81 cases graphiques avec l'état du modèle (sélection, validation, brouillon).
     */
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
                        JLabel  lbl            = (JLabel) this.tabPnlCases[ligB][colB][ligC][colC].getComponent(0);
                        boolean estSelectionne = (ligB == this.ligBlocSelect && colB == this.colBlocSelect &&
                                                  ligC == this.ligCaseSelect && colC == this.colCaseSelect);

                        // Applique l'encadrement orange uniquement sur la case sélectionnée
                        this.tabPnlCases[ligB][colB][ligC][colC].setBorder(
                            estSelectionne ? this.tabBorduresSelection[ligB][colB][ligC][colC]
                                           : this.tabBorduresNormales[ligB][colB][ligC][colC]
                        );

                        // En mode validation, colore les saisies joueur en vert (juste) ou rouge (faux)
                        if (this.modeValidation && this.ctrl.estCaseModifiable(ligB, colB, ligC, colC))
                        {
                            lbl.setForeground(this.ctrl.estCaseValide(ligB, colB, ligC, colC)
                                ? ConstantesIHM.COULEUR_VERT_VALIDE
                                : ConstantesIHM.COULEUR_ROUGE_ERREUR);
                        }
                        else
                        {
                            lbl.setForeground(Color.BLACK);
                        }

                        this.tabPnlCases[ligB][colB][ligC][colC].setBackground(Color.WHITE);

                        // Si la case est vide (0), affiche les notes de brouillon ; sinon affiche sa valeur
                        CardLayout croupier    = (CardLayout) this.tabPnlCases[ligB][colB][ligC][colC].getLayout();
                        int        vraiChiffre = this.ctrl.getNombre(ligB, colB, ligC, colC);

                        if (vraiChiffre == 0)
                        {
                            lbl.setText("");
                            croupier.show(this.tabPnlCases[ligB][colB][ligC][colC], "BROUILLON");
                        }
                        else
                        {
                            lbl.setText(String.valueOf(vraiChiffre));
                            lbl.setFont(new Font("Sans-Serif", this.ctrl.estCaseModifiable(ligB, colB, ligC, colC) ? Font.ITALIC : Font.BOLD, 24));
                            croupier.show(this.tabPnlCases[ligB][colB][ligC][colC], "VALEUR");
                        }
                    }
                }
            }
        }

        // Active ou désactive le bouton Annuler selon le contenu de la pile
        this.btnAnnuler.setEnabled(this.ctrl.peutAnnuler());
        if (!this.btnAnnuler.isEnabled())
        {
            this.btnAnnuler.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            if (this.pnlBoutons != null && this.btnAnnuler.getMousePosition() != null)
                this.pnlBoutons.setCursor(java.awt.dnd.DragSource.DefaultCopyNoDrop);
        }

        this.repaint();
    }

    /**
     * Met à jour le compteur d'exemplaires restants (0 à 9) sous chaque chiffre du pavé numérique.
     */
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
                        btn.setBackground(Color.WHITE);
                }
            }
        }
    }

    /**
     * Fait clignoter une case en rouge pendant 250 ms lorsqu'un placement ou échange est interdit.
     *
     * @param ligB Indice de ligne du bloc
     * @param colB Indice de colonne du bloc
     * @param ligC Indice de ligne interne
     * @param colC Indice de colonne interne
     */
    private void flashCaseRefusee(int ligB, int colB, int ligC, int colC)
    {
        this.tabPnlCases[ligB][colB][ligC][colC].setBackground(ConstantesIHM.COULEUR_ROUGE_ERREUR);
        Timer timer = new Timer(250, evt -> this.majPlateau());
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * Initialise le nombre d'indices selon la difficulté (5 Facile, 3 Moyen, 1 Difficile).
     */
    private void initBoutonIndice()
    {
        int difficulte = this.ctrl.getDifficulte();
        this.nbIndicesRestants = (difficulte == 0) ? 5 : (difficulte == 1 ? 3 : 1);
        this.btnIndice.setText("  " + this.nbIndicesRestants);
        this.btnIndice.setEnabled(this.nbIndicesRestants > 0);
    }

    /**
     * Réinitialise le compteur de validations à {@code NB_VALIDATIONS_MAX}.
     */
    private void initNbValidations()
    {
        this.nbValidationsRestantes = NB_VALIDATIONS_MAX;
        this.majAffichageValidation();
    }

    /**
     * Actualise le label affichant les validations restantes.
     */
    private void majAffichageValidation()
    {
        this.lblNbValidations.setText(String.valueOf(this.nbValidationsRestantes));
    }

    /**
     * Efface toutes les saisies et notes de brouillon du joueur en conservant la grille de départ.
     */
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

        // Parcours des 81 cases pour vider les notes de brouillon et les chiffres modifiables
        for (int ligB = 0; ligB < 3; ligB++)
        {
            for (int colB = 0; colB < 3; colB++)
            {
                for (int ligC = 0; ligC < 3; ligC++)
                {
                    for (int colC = 0; colC < 3; colC++)
                    {
                        JPanel pnlBrouillon = (JPanel) this.tabPnlCases[ligB][colB][ligC][colC].getComponent(1);
                        for (int i = 0; i < 9; i++)
                            ((JLabel) pnlBrouillon.getComponent(i)).setText("");

                        if (this.ctrl.estCaseModifiable(ligB, colB, ligC, colC))
                        {
                            JLabel lblContenu    = (JLabel) this.tabPnlCases[ligB][colB][ligC][colC].getComponent(0);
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

    /**
     * Génère une nouvelle grille vierge de même difficulté et réinitialise les compteurs.
     */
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

    /*-------------------------------*/
    /*       Classes internes        */
    /*-------------------------------*/

    /**
     * Écouteur souris attaché à chaque case du plateau pour gérer le clic gauche
     * (sélection, placement, échange entre deux cases, brouillon) et le clic droit (effacement).
     */
    private class GereSouris extends MouseAdapter
    {
        /** Indice de ligne du bloc de la case écoutée (0 à 2) */
        private int ligBloc;

        /** Indice de colonne du bloc de la case écoutée (0 à 2) */
        private int colBloc;

        /** Indice de ligne interne de la case écoutée (0 à 2) */
        private int ligCase;

        /** Indice de colonne interne de la case écoutée (0 à 2) */
        private int colCase;

        /**
         * Mémorise les coordonnées 4D de la case associée à cet écouteur.
         *
         * @param lig  Indice de ligne du bloc (0 à 2)
         * @param col  Indice de colonne du bloc (0 à 2)
         * @param lig2 Indice de ligne interne (0 à 2)
         * @param col2 Indice de colonne interne (0 à 2)
         */
        public GereSouris(int lig, int col, int lig2, int col2)
        {
            this.ligBloc = lig;
            this.colBloc = col;
            this.ligCase = lig2;
            this.colCase = col2;
        }

        /**
         * Gère les clics souris sur la case (effacement au clic droit, échange, placement ou note brouillon).
         *
         * @param e Événement souris déclenché
         */
        @Override
        public void mousePressed(MouseEvent e)
        {
            // Bloque toute interaction si la partie est gagnée ou si la case est verrouillée
            if (ctrl.estGagne() || !ctrl.estCaseModifiable(this.ligBloc, this.colBloc, this.ligCase, this.colCase))
                return;

            // Clic droit : effacement rapide du contenu de la case
            if (SwingUtilities.isRightMouseButton(e))
            {
                JLabel lblContenu    = (JLabel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(0);
                String chiffreEfface = lblContenu.getText();

                if (!chiffreEfface.isEmpty() && !chiffreEfface.equals("0"))
                {
                    ctrl.effacerChiffre(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
                    lblContenu.setText("");
                    lblContenu.setForeground(null);

                    modeValidation = false;
                    ligBlocSelect  = -1; colBlocSelect = -1;
                    ligCaseSelect  = -1; colCaseSelect = -1;
                    grpBtn.clearSelection();
                    btnActif       = null;
                    majBoutons();
                    majPlateau();
                }
                return;
            }

            if (!modeBrouillon)
            {
                // Échange entre une première case déjà sélectionnée et cette seconde case
                if (ligBlocSelect != -1 && btnActif == null)
                {
                    int     valPremiereCase  = ctrl.getNombre(ligBlocSelect, colBlocSelect, ligCaseSelect, colCaseSelect);
                    boolean sourceModifiable = ctrl.estCaseModifiable(ligBlocSelect, colBlocSelect, ligCaseSelect, colCaseSelect);

                    if (valPremiereCase != 0 && sourceModifiable &&
                        (ligBlocSelect != this.ligBloc || colBlocSelect != this.colBloc || ligCaseSelect != this.ligCase || colCaseSelect != this.colCase))
                    {
                        if (!ctrl.echangerNbr(ligBlocSelect, colBlocSelect, ligCaseSelect, colCaseSelect, this.ligBloc, this.colBloc, this.ligCase, this.colCase))
                        {
                            flashCaseRefusee(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
                            return;
                        }

                        modeValidation = false;
                        ligBlocSelect  = -1; colBlocSelect = -1;
                        ligCaseSelect  = -1; colCaseSelect = -1;
                        majPlateau();
                        majBoutons();
                        return;
                    }
                }

                // Bascule la sélection de la case cliquée
                if (ligBlocSelect == this.ligBloc && colBlocSelect == this.colBloc &&
                    ligCaseSelect == this.ligCase && colCaseSelect == this.colCase)
                {
                    ligBlocSelect = -1; colBlocSelect = -1;
                    ligCaseSelect = -1; colCaseSelect = -1;
                }
                else
                {
                    ligBlocSelect = this.ligBloc; colBlocSelect = this.colBloc;
                    ligCaseSelect = this.ligCase; colCaseSelect = this.colCase;
                }

                // Si un chiffre est actif sur le pavé et que la case est vide, on le place
                if (btnActif != null && ctrl.getNombre(this.ligBloc, this.colBloc, this.ligCase, this.colCase) == 0)
                {
                    int valeur = Integer.parseInt(btnActif.getActionCommand());

                    if (!ctrl.setNbrCase(this.ligBloc, this.colBloc, this.ligCase, this.colCase, valeur))
                    {
                        ligBlocSelect = -1; colBlocSelect = -1;
                        ligCaseSelect = -1; colCaseSelect = -1;
                        flashCaseRefusee(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
                        return;
                    }

                    JLabel lblContenu = (JLabel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(0);
                    lblContenu.setForeground(Color.BLACK);

                    grpBtn.clearSelection();
                    btnActif = null;
                    majBoutons();

                    ligBlocSelect  = -1; colBlocSelect = -1;
                    ligCaseSelect  = -1; colCaseSelect = -1;
                    modeValidation = false;
                }
                majPlateau();
            }
            else
            {
                // Mode brouillon : ajoute ou retire le candidat dans la mini-grille 3x3 si la case est vide
                if (btnActif != null && ctrl.getNombre(this.ligBloc, this.colBloc, this.ligCase, this.colCase) == 0)
                {
                    int    valeur       = Integer.parseInt(btnActif.getActionCommand());
                    JPanel pnlBrouillon = (JPanel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(1);
                    JLabel lblPetitNum  = (JLabel) pnlBrouillon.getComponent(valeur - 1);

                    lblPetitNum.setText(lblPetitNum.getText().isEmpty() ? String.valueOf(valeur) : "");
                }
                majPlateau();
            }
        }

        /**
         * Met en surbrillance la case survolée si elle est modifiable et adapte le curseur.
         *
         * @param e Événement d'entrée de souris
         */
        @Override
        public void mouseEntered(MouseEvent e)
        {
            if (ctrl.estGagne()) return;

            if (!ctrl.estCaseModifiable(this.ligBloc, this.colBloc, this.ligCase, this.colCase))
            {
                tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setCursor(java.awt.dnd.DragSource.DefaultCopyNoDrop);
                return;
            }

            tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setCursor(new Cursor(Cursor.HAND_CURSOR));
            if (ligBlocSelect != this.ligBloc || colBlocSelect != this.colBloc || ligCaseSelect != this.ligCase || colCaseSelect != this.colCase)
                tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setBackground(ConstantesIHM.COULEUR_BLEU_SURVOL);
        }

        /**
         * Rétablit le fond blanc et le curseur par défaut lorsque la souris quitte la case.
         *
         * @param e Événement de sortie de souris
         */
        @Override
        public void mouseExited(MouseEvent e)
        {
            if (ctrl.estGagne()) return;

            tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            if (!ctrl.estCaseModifiable(this.ligBloc, this.colBloc, this.ligCase, this.colCase)) return;

            if (ligBlocSelect != this.ligBloc || colBlocSelect != this.colBloc || ligCaseSelect != this.ligCase || colCaseSelect != this.colCase)
                tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].setBackground(Color.WHITE);
        }
    }

    /**
     * Gestionnaire de dépôt permettant de relâcher par glisser-déposer un chiffre du pavé
     * directement sur une case modifiable ou dans sa grille de brouillon.
     */
    private class GereDepot extends TransferHandler
    {
        /** Indice de ligne du bloc de la case réceptrice (0 à 2) */
        private int ligBloc;

        /** Indice de colonne du bloc de la case réceptrice (0 à 2) */
        private int colBloc;

        /** Indice de ligne interne de la case réceptrice (0 à 2) */
        private int ligCase;

        /** Indice de colonne interne de la case réceptrice (0 à 2) */
        private int colCase;

        /**
         * Mémorise les coordonnées 4D de la case réceptrice.
         *
         * @param lig  Indice de ligne du bloc (0 à 2)
         * @param col  Indice de colonne du bloc (0 à 2)
         * @param lig2 Indice de ligne interne (0 à 2)
         * @param col2 Indice de colonne interne (0 à 2)
         */
        public GereDepot(int lig, int col, int lig2, int col2)
        {
            this.ligBloc = lig;
            this.colBloc = col;
            this.ligCase = lig2;
            this.colCase = col2;
        }

        /**
         * Indique si le composant accepte le dépôt d'une donnée textuelle (uniquement si la case est modifiable).
         *
         * @param support Contexte de transfert glisser-déposer
         * @return {@code true} si le dépôt est autorisé sur cette case, {@code false} sinon
         */
        @Override
        public boolean canImport(TransferSupport support)
        {
            if (!support.isDrop() || !support.isDataFlavorSupported(DataFlavor.stringFlavor))
                return false;
            return ctrl.estCaseModifiable(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
        }

        /**
         * Exécute l'importation du chiffre relâché sur la case (en mode brouillon ou en mode normal).
         *
         * @param support Contexte de transfert contenant la valeur glissée
         * @return {@code true} si l'insertion a réussi, {@code false} sinon
         */
        @Override
        public boolean importData(TransferSupport support)
        {
            if (!canImport(support) || ctrl.estGagne())
                return false;

            try
            {
                String donnees       = (String) support.getTransferable().getTransferData(DataFlavor.stringFlavor);
                int    valeurAjoutee = Integer.parseInt(donnees);

                if (ctrl.estComplet(valeurAjoutee))
                    return false;

                // Dépôt en mode brouillon : bascule la note candidate sur une case vide
                if (modeBrouillon)
                {
                    if (ctrl.getNombre(this.ligBloc, this.colBloc, this.ligCase, this.colCase) != 0)
                        return false;

                    JPanel pnlBrouillon = (JPanel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(1);
                    JLabel lblPetitNum  = (JLabel) pnlBrouillon.getComponent(valeurAjoutee - 1);
                    lblPetitNum.setText(lblPetitNum.getText().isEmpty() ? String.valueOf(valeurAjoutee) : "");

                    majPlateau();
                    return true;
                }

                // Dépôt en mode normal : tente le placement et clignote en rouge si interdit
                if (!ctrl.setNbrCase(this.ligBloc, this.colBloc, this.ligCase, this.colCase, valeurAjoutee))
                {
                    flashCaseRefusee(this.ligBloc, this.colBloc, this.ligCase, this.colCase);
                    return false;
                }

                JLabel lblContenu = (JLabel) tabPnlCases[this.ligBloc][this.colBloc][this.ligCase][this.colCase].getComponent(0);
                lblContenu.setForeground(Color.BLACK);

                if (grpBtn != null)
                    grpBtn.clearSelection();

                ligBlocSelect  = -1; colBlocSelect = -1;
                ligCaseSelect  = -1; colCaseSelect = -1;
                modeValidation = false;
                btnActif       = null;

                majBoutons();
                majPlateau();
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