package vue;

import java.io.File;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.Box.*;
import java.util.List;
import modele.AlgoGraph;
import modele.Centre;
import modele.District;
import modele.Itineraire;
import modele.TypeCentre;

public class Fenetre extends JFrame {

    // =========================================================================
    // ATTRIBUTS
    // =========================================================================
    private VueLogo vueLogo;
    private VueTournee vueTournee;

    /* Onglets */
    private JTabbedPane tabbedPaneDistricts;
    private JLabel lblPlus;

    /* Légende Interactive */
    private boolean estDerouleLegInteract = true;
    private JPanel panelLegendeInteractive;
    private JPanel panelContenuLegInteract;
    private JLabel lblLegInteract;
    private JCheckBox chkFiabilite;
    private JCheckBox chkDuree;
    private JCheckBox chkDistance;

    /* Itinéraire */
    private boolean estDerouleItineraire = true;
    private JPanel panelItineraire;
    private JPanel panelContenuItineraire;
    private JLabel lblItineraire;
    private JComboBox<String> cbCentreDepart;
    private JComboBox<String> cbCentreArrive;
    private JComboBox<String> cbCritere;
    private JButton btnInverser;
    private JButton btnValider;

    // =========================================================================
    // CONSTRUCTEUR
    // =========================================================================
    public Fenetre() {
        super("MedWay");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
        this.getContentPane().setBackground(Color.BLACK);

        this.initComposants();
        this.initEcouteurs();

        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    // =========================================================================
    // INITIALISATION DES COMPOSANTS
    // =========================================================================
    private void initComposants() {
        this.initLogo();
        this.initLegendeInteractive();
        this.initItineraire();
        this.initOngletsDistrict();
        
        this.vueTournee = new VueTournee(tabbedPaneDistricts);

        JPanel panelPrincipale = new JPanel(new BorderLayout());
        panelPrincipale.setBackground(Color.BLACK);

        // Panneau latéral gauche
        JPanel panelGauche = new JPanel(new GridBagLayout());
        panelGauche.setBackground(new Color(13, 11, 11));

        GridBagConstraints gcGauche = new GridBagConstraints();
        gcGauche.gridx = 0;
        gcGauche.gridy = 0;
        gcGauche.fill = GridBagConstraints.HORIZONTAL;
        gcGauche.anchor = GridBagConstraints.NORTH;
        gcGauche.weightx = 1.0;
        gcGauche.weighty = 0.0; // Hauteur fixe pour les composants du haut

        panelGauche.add(vueLogo, gcGauche);

        gcGauche.gridy++;
        panelGauche.add(panelLegendeInteractive, gcGauche);

        gcGauche.gridy++;
        panelGauche.add(panelItineraire, gcGauche);
        
        gcGauche.gridy++;
        panelGauche.add(vueTournee, gcGauche);

        // Correction du bug de repositionnement : la Glue prend tout l'espace restant en bas
        gcGauche.gridy++;
        gcGauche.weighty = 1.0;
        gcGauche.fill = GridBagConstraints.BOTH;
        panelGauche.add(Box.createVerticalGlue(), gcGauche);

        panelPrincipale.add(panelGauche, BorderLayout.WEST);
        panelPrincipale.add(tabbedPaneDistricts, BorderLayout.CENTER);

        this.setContentPane(panelPrincipale);
        this.getContentPane().setPreferredSize(new Dimension(1440, 800));
    }

    private void initLogo() {
        vueLogo = new VueLogo("Medway");
    }

    private void initOngletsDistrict() {
        tabbedPaneDistricts = new JTabbedPane();
        tabbedPaneDistricts.setTabPlacement(JTabbedPane.TOP);
        tabbedPaneDistricts.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPaneDistricts.setPreferredSize(new Dimension(1150, 80));
        tabbedPaneDistricts.setBackground(new Color(13, 11, 11));
        tabbedPaneDistricts.setFocusable(false);
        tabbedPaneDistricts.setBorder(BorderFactory.createEmptyBorder());

        tabbedPaneDistricts.addTab("", null);
        int indexPlus = tabbedPaneDistricts.getTabCount() - 1;
        tabbedPaneDistricts.setTabComponentAt(indexPlus, creerBoutonAjout());
        tabbedPaneDistricts.setEnabledAt(indexPlus, false);

        mettreAJourCouleursOnglets();
    }

    private void initLegendeInteractive() {
        panelLegendeInteractive = new JPanel(new GridBagLayout());
        panelLegendeInteractive.setBackground(new Color(13, 11, 11));
        panelLegendeInteractive.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        this.construireLegendeInteractive();

        // Panel contenu avec GridBagLayout pour alignement garanti à gauche
        panelContenuLegInteract = new JPanel(new GridBagLayout());
        panelContenuLegInteract.setBackground(new Color(40, 40, 40));
        panelContenuLegInteract.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints gcInterne = new GridBagConstraints();
        gcInterne.gridx = 0;
        gcInterne.fill = GridBagConstraints.HORIZONTAL;
        gcInterne.weightx = 1.0;
        gcInterne.anchor = GridBagConstraints.WEST;
        gcInterne.insets = new Insets(2, 0, 2, 0);

        gcInterne.gridy = 0; panelContenuLegInteract.add(chkFiabilite, gcInterne);
        gcInterne.gridy = 1; panelContenuLegInteract.add(chkDuree,     gcInterne);
        gcInterne.gridy = 2; panelContenuLegInteract.add(chkDistance,  gcInterne);

        gcInterne.gridy = 3;
        gcInterne.insets = new Insets(10, 0, 2, 0);
        panelContenuLegInteract.add(new JSeparator(SwingConstants.HORIZONTAL), gcInterne);

        int row = 4;
        for (TypeCentre type : TypeCentre.values()) {
            String id = type.name();
            String labelTexte = switch (type) {
                case Nutrition -> "Centre de nutrition";
                case Maternite -> "Maternité";
                case Bloc      -> "Bloc opératoire";
            };
            gcInterne.gridy = row++;
            gcInterne.insets = new Insets(2, 0, 2, 0);
            panelContenuLegInteract.add(creerLigneLegende(labelTexte, id), gcInterne);
        }

        // Assemblage du panel principal
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.weightx = 1.0;

        lblLegInteract = new JLabel("Légende interactive  ▼");
        lblLegInteract.setForeground(Color.WHITE);
        lblLegInteract.setFont(new Font("Jost", Font.PLAIN, 16));
        gc.gridy = 0;
        panelLegendeInteractive.add(lblLegInteract, gc);

        gc.gridy = 1;
        gc.insets = new Insets(8, 0, 8, 0);
        JSeparator sepLeg = new JSeparator(SwingConstants.HORIZONTAL);
        sepLeg.setForeground(Color.WHITE);
        panelLegendeInteractive.add(sepLeg, gc);

        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 0, 0);
        panelLegendeInteractive.add(panelContenuLegInteract, gc);
    }

    


    private void construireLegendeInteractive() {
        // Fonction locale pour créer une checkbox stylisée
        java.util.function.Function<String, JCheckBox> creerCb = (label) -> {
            JCheckBox cb = new JCheckBox("  " + label);
            cb.setForeground(Color.WHITE);
            cb.setBackground(new Color(40, 40, 40));
            cb.setFocusPainted(false);
            cb.setFont(new Font("Inter", Font.PLAIN, 13));
            cb.setAlignmentX(Component.LEFT_ALIGNMENT);
            cb.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
            cb.setAlignmentX(Component.LEFT_ALIGNMENT);
            // (déjà présent, mais assure-toi que le MaximumSize est contraint)
            cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, cb.getPreferredSize().height));

            cb.setIcon(new javax.swing.Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(60, 60, 60));
                    g2.fillRoundRect(x, y, 16, 16, 4, 4);
                    g2.setColor(new Color(100, 100, 100));
                    g2.drawRoundRect(x, y, 16, 16, 4, 4);
                    if (((JCheckBox)c).isSelected()) {
                        g2.setColor(new Color(52, 152, 219));
                        g2.fillRoundRect(x + 4, y + 4, 8, 8, 2, 2);
                    }
                }
                @Override public int getIconWidth() { return 20; }
                @Override public int getIconHeight() { return 20; }
            });
            return cb;
        };

        chkFiabilite = creerCb.apply("Afficher Fiabilité");
        chkDuree     = creerCb.apply("Afficher Durée");
        chkDistance  = creerCb.apply("Afficher Distance");

        chkFiabilite.setMaximumSize(new Dimension(Integer.MAX_VALUE, chkFiabilite.getPreferredSize().height));
        chkDuree.setMaximumSize(new Dimension(Integer.MAX_VALUE, chkDuree.getPreferredSize().height));
        chkDistance.setMaximumSize(new Dimension(Integer.MAX_VALUE, chkDistance.getPreferredSize().height));

        // Ajout des listeners ici une seule fois
        for (JCheckBox cb : new JCheckBox[]{chkFiabilite, chkDuree, chkDistance}) {
            cb.addActionListener(e -> mettreAJourLabelsAretes());
        }
    }

    private void mettreAJourLabelsAretes() {
        // Récupérer le graph du district actif
        // (Adapte selon comment tu accèdes au district courant)
        Graph g = tabbedPaneDistricts.getSelectedComponent() instanceof VueDistrict ? 
                ((VueDistrict)tabbedPaneDistricts.getSelectedComponent()).getDistrict().getGraphDistrict() : null;
        
        if (g == null) return;

        for (Edge e : g.getEdgeSet()) {
            StringBuilder label = new StringBuilder();
            
            // On récupère les valeurs depuis les attributs de l'arête
            // Assure-toi que tes arêtes ont bien ces attributs (distance, duree, fiabilite)
            if (chkDistance.isSelected())  label.append("Dist: ").append(e.getAttribute("distance").toString()).append(" ");
            if (chkDuree.isSelected())     label.append("Dur: ").append(e.getAttribute("duree").toString()).append(" ");
            if (chkFiabilite.isSelected()) label.append("Fia: ").append(e.getAttribute("fiabilite").toString()).append(" ");

            if (label.length() > 0) {
                e.setAttribute("ui.label", label.toString().trim());
            } else {
                e.removeAttribute("ui.label");
            }
        }
    }

    private void initItineraire() {
        panelItineraire = new JPanel(new GridBagLayout());
        panelItineraire.setBackground(new Color(13, 11, 11));
        panelItineraire.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1.0;

        lblItineraire = new JLabel("Légende itinéraire  ▼");
        lblItineraire.setForeground(Color.WHITE);
        lblItineraire.setFont(new Font("Jost", Font.PLAIN, 16));
        panelItineraire.add(lblItineraire, gc);

        JSeparator separation = new JSeparator(SwingConstants.HORIZONTAL);
        separation.setPreferredSize(new Dimension(1, 1));
        separation.setForeground(Color.WHITE);
        gc.gridy++;
        gc.insets = new Insets(8, 0, 8, 0);
        panelItineraire.add(separation, gc);

        panelContenuItineraire = new JPanel(new GridBagLayout());
        panelContenuItineraire.setBackground(new Color(13, 11, 11));
        GridBagConstraints gcForm = new GridBagConstraints();
        gcForm.fill = GridBagConstraints.HORIZONTAL;
        gcForm.insets = new Insets(6, 5, 6, 5);

        Font fontComp = new Font("Inter", Font.PLAIN, 14);
        Color fondStyle = new Color(76, 76, 76);

        cbCentreDepart = new JComboBox<>();
        cbCentreDepart.addItem("Départ...");
        cbCentreDepart.setBackground(fondStyle);
        cbCentreDepart.setForeground(Color.WHITE);
        cbCentreDepart.setFont(fontComp);

        cbCentreArrive = new JComboBox<>();
        cbCentreArrive.addItem("Arrivée...");
        cbCentreArrive.setBackground(fondStyle);
        cbCentreArrive.setForeground(Color.WHITE);
        cbCentreArrive.setFont(fontComp);

        btnInverser = new JButton("Inverser");
        btnInverser.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnInverser.setForeground(Color.WHITE);
        btnInverser.setBackground(fondStyle);
        btnInverser.setFocusPainted(false);

        cbCritere = new JComboBox<>(new String[]{"durée", "fiabilité"});
        cbCritere.setBackground(fondStyle);
        cbCritere.setForeground(Color.WHITE);
        cbCritere.setFont(fontComp);
        cbCritere.setPreferredSize(new Dimension(110, 30));

        btnValider = new JButton("OK");
        btnValider.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnValider.setForeground(new Color(46, 204, 113));
        btnValider.setBackground(fondStyle);
        btnValider.setFocusPainted(false);

        gcForm.gridx = 0; gcForm.gridy = 0;
        panelContenuItineraire.add(cbCentreDepart, gcForm);

        gcForm.gridx = 1; gcForm.gridy = 0; gcForm.gridheight = 2;
        gcForm.fill = GridBagConstraints.VERTICAL;
        panelContenuItineraire.add(btnInverser, gcForm);

        gcForm.gridx = 0; gcForm.gridy = 1; gcForm.gridheight = 1;
        gcForm.fill = GridBagConstraints.HORIZONTAL;
        panelContenuItineraire.add(cbCentreArrive, gcForm);

        gcForm.gridx = 0; gcForm.gridy = 2;
        panelContenuItineraire.add(cbCritere, gcForm);

        gcForm.gridx = 1; gcForm.gridy = 2;
        panelContenuItineraire.add(btnValider, gcForm);

        gc.gridy++;
        gc.insets = new Insets(0, 0, 0, 0);
        panelItineraire.add(panelContenuItineraire, gc);
    }

    // =========================================================================
    // MÉTHODE CENTRALISÉE POUR LES ÉCOUTEURS
    // =========================================================================
    private void initEcouteurs() {
        tabbedPaneDistricts.addChangeListener(e -> {
            mettreAJourCouleursOnglets();
            mettreAJourContenuCombos();
        });

        lblLegInteract.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                estDerouleLegInteract = !estDerouleLegInteract;
                panelContenuLegInteract.setVisible(estDerouleLegInteract);
                lblLegInteract.setText(estDerouleLegInteract ? "Légende interactive  ▼" : "Légende interactive  ►");
                Fenetre.this.pack();
            }
        });

        lblItineraire.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                estDerouleItineraire = !estDerouleItineraire;
                panelContenuItineraire.setVisible(estDerouleItineraire);
                lblItineraire.setText(estDerouleItineraire ? "Légende itinéraire  ▼" : "Légende itinéraire  ►");
                Fenetre.this.pack();
            }
        });

        btnInverser.addActionListener(e -> {
            int indexDepart = cbCentreDepart.getSelectedIndex();
            int indexArrive = cbCentreArrive.getSelectedIndex();
            cbCentreDepart.setSelectedIndex(indexArrive);
            cbCentreArrive.setSelectedIndex(indexDepart);
        });

        btnValider.addActionListener(new EcouteurBtnValider());
    }

    // =========================================================================
    // COUCHE LOGIQUE ET RENDU INTERACTION
    // =========================================================================
    private JPanel creerLigneLegende(String txtLbl, String id) {
        JPanel panelLigneLegende = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelLigneLegende.setBackground(new Color(40, 40, 40));

        // Définition des couleurs selon le type
        Color couleurPastille = Color.GRAY;
        switch (id) {
            case "Maternite" -> couleurPastille = new Color(231, 76, 60);
            case "Bloc"      -> couleurPastille = new Color(52, 152, 219);
            case "Nutrition" -> couleurPastille = new Color(46, 204, 113);
        }

        // Pastille de couleur (le petit carré à côté du texte)
        JPanel pastille = new JPanel();
        pastille.setPreferredSize(new Dimension(16, 16));
        pastille.setBackground(couleurPastille);
        pastille.setBorder(BorderFactory.createLineBorder(new Color(30, 30, 30), 1));

        // Création de la checkbox avec le style "Flat Design" harmonisé
        JCheckBox checkBox = new JCheckBox();
        checkBox.setSelected(true);
        checkBox.setOpaque(false);
        checkBox.setFocusPainted(false);
        checkBox.setName(id);
        
        // Application du même style d'icône que dans construireLegendeInteractive
        checkBox.setIcon(new javax.swing.Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Fond de la case
                g2.setColor(new Color(60, 60, 60));
                g2.fillRoundRect(x, y, 16, 16, 4, 4);
                // Bordure
                g2.setColor(new Color(100, 100, 100));
                g2.drawRoundRect(x, y, 16, 16, 4, 4);
                // Coche bleue
                if (((JCheckBox)c).isSelected()) {
                    g2.setColor(new Color(52, 152, 219));
                    g2.fillRoundRect(x + 4, y + 4, 8, 8, 2, 2);
                }
            }
            @Override public int getIconWidth() { return 20; }
            @Override public int getIconHeight() { return 20; }
        });

        checkBox.addItemListener(e -> genererAction(checkBox.getName(), e.getStateChange() == ItemEvent.SELECTED));

        JLabel lblLegende = new JLabel(txtLbl);
        lblLegende.setForeground(Color.WHITE);
        lblLegende.setFont(new Font("Inter", Font.PLAIN, 14));

        // Ajout des composants dans l'ordre : Checkbox -> Pastille -> Texte
        panelLigneLegende.add(checkBox);
        panelLigneLegende.add(pastille);
        panelLigneLegende.add(lblLegende);

        return panelLigneLegende;
    }

    private void ajouterNouvelOnglet(String titre, District d) {
        VueDistrict vueD = new VueDistrict(this, d);
        int index = Math.max(0, tabbedPaneDistricts.getTabCount() - 1);
        tabbedPaneDistricts.insertTab(titre, null, vueD, null, index);
        tabbedPaneDistricts.setTabComponentAt(index, creerOnglet(titre));
        tabbedPaneDistricts.setSelectedIndex(index);
    }

    private JPanel creerOnglet(String titre) {
        JPanel panelOnglet = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelOnglet.setOpaque(true);

        JLabel lblOnglet = new JLabel(titre);
        lblOnglet.setFont(new Font("Inter", Font.PLAIN, 14));

        JButton btnFermer = new JButton("x");
        btnFermer.setFont(new Font("Arial", Font.BOLD, 16));
        btnFermer.setBorder(null);
        btnFermer.setContentAreaFilled(false);
        btnFermer.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFermer.addActionListener(e -> {
            int i = tabbedPaneDistricts.indexOfTabComponent(panelOnglet);
            if (i != -1) {
                tabbedPaneDistricts.remove(i);
                mettreAJourCouleursOnglets();
            }
        });

        panelOnglet.add(lblOnglet);
        panelOnglet.add(btnFermer);
        return panelOnglet;
    }

    private void mettreAJourCouleursOnglets() {
        int indexSelectionne = tabbedPaneDistricts.getSelectedIndex();
        Color couleurSelectionne = new Color(1, 128, 219);
        Color couleurInactif = new Color(76, 110, 135);

        for (int i = 0; i < tabbedPaneDistricts.getTabCount() - 1; i++) {
            Component tabComp = tabbedPaneDistricts.getTabComponentAt(i);
            if (tabComp instanceof JPanel) {
                JPanel panel = (JPanel) tabComp;
                JLabel lbl = (JLabel) panel.getComponent(0);
                JButton btn = (JButton) panel.getComponent(1);

                if (i == indexSelectionne) {
                    panel.setBackground(couleurSelectionne);
                    lbl.setForeground(Color.WHITE);
                    btn.setForeground(Color.WHITE);
                } else {
                    panel.setBackground(couleurInactif);
                    lbl.setForeground(new Color(220, 220, 220));
                    btn.setForeground(new Color(220, 220, 220));
                }
            }
        }
    }

    private JLabel creerBoutonAjout() {
        lblPlus = new JLabel(" + ");
        lblPlus.setForeground(Color.WHITE);
        lblPlus.setFont(new Font("Arial", Font.BOLD, 20));
        lblPlus.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblPlus.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String[] choix = {"ChargerCSV", "GenererAlea"};
                int reponse = JOptionPane.showOptionDialog(Fenetre.this, "Choisir une option", "Ajouter district",
                        0, JOptionPane.QUESTION_MESSAGE, null, choix, choix[0]);
                
                if (reponse != JOptionPane.CLOSED_OPTION) {
                    if (reponse == 0) {
                        JFileChooser chooser = new JFileChooser();
                        if (chooser.showOpenDialog(Fenetre.this) == JFileChooser.APPROVE_OPTION) {
                            File f = chooser.getSelectedFile();
                            District d = District.chargerCSV(f.getAbsolutePath());
                            if (d != null) {
                                ajouterNouvelOnglet("District " + tabbedPaneDistricts.getTabCount(), d);
                            }
                        }
                    } else {
                        String input = JOptionPane.showInputDialog(null, "Nombre de sommets", "Saisie", JOptionPane.QUESTION_MESSAGE);
                        if(input != null) {
                            int nbAlea = Integer.parseInt(input);
                            District d = District.genererAlea(nbAlea);
                            ajouterNouvelOnglet("District " + tabbedPaneDistricts.getTabCount(), d);
                        }
                    }
                }
            }
        });
        return lblPlus;
    }

    private void genererAction(String nomId, boolean estCochee) {
        int index = tabbedPaneDistricts.getSelectedIndex();
        if (index >= 0 && index < tabbedPaneDistricts.getTabCount() - 1) {
            Component comp = tabbedPaneDistricts.getComponentAt(index);
            if (comp instanceof VueDistrict) {
                District districtActif = ((VueDistrict) comp).getDistrict();
                for (Centre c : districtActif.getLstCentres()) {
                    if (c.getTypeCentre().name().equals(nomId)) {
                        c.getNode().setAttribute("ui.class", estCochee ? nomId : "masque");
                    }
                }
            }
        }
    }

    private void mettreAJourContenuCombos() {
        int index = tabbedPaneDistricts.getSelectedIndex();
        if (index >= 0 && index < tabbedPaneDistricts.getTabCount() - 1) {
            Component comp = tabbedPaneDistricts.getComponentAt(index);
            if (comp instanceof VueDistrict) {
                District districtActif = ((VueDistrict) comp).getDistrict();
                DefaultComboBoxModel<String> modelDepart = new DefaultComboBoxModel<>();
                DefaultComboBoxModel<String> modelArrivee = new DefaultComboBoxModel<>();

                for (Centre c : districtActif.getLstCentres()) {
                    modelDepart.addElement(c.getNomCentre());
                    modelArrivee.addElement(c.getNomCentre());
                }
                cbCentreDepart.setModel(modelDepart);
                cbCentreArrive.setModel(modelArrivee);
            }
        } else {
            cbCentreDepart.setModel(new DefaultComboBoxModel<>(new String[]{"Départ..."}));
            cbCentreArrive.setModel(new DefaultComboBoxModel<>(new String[]{"Arrivée..."}));
        }
    }

    public void tracerCheminEnBleu(District district, Itineraire itineraire) {
        // Nettoyage complet des styles inline résiduels pour éviter les superpositions figées
        for (Edge e : district.getGraphDistrict().getEdgeSet()) { e.removeAttribute("ui.style"); }
        for (Node n : district.getGraphDistrict().getNodeSet()) { n.removeAttribute("ui.style"); }

        StyleGraphe.appliquer(district);

        for (Edge e : itineraire.getPath().getEdgePath()) {
            e.setAttribute("ui.class", "cheminBleu");
        }
        for (Node n : itineraire.getPath().getNodePath()) {
            Object type = n.getAttribute("type");
            if ("Maternite".equals(type))      n.setAttribute("ui.class", "cheminBleuMaternite");
            else if ("Bloc".equals(type))      n.setAttribute("ui.class", "cheminBleuBloc");
            else if ("Nutrition".equals(type)) n.setAttribute("ui.class", "cheminBleuNutrition");
        }
    }

    public JComboBox<String> getCbCentreDepart() { return cbCentreDepart; }
    public JComboBox<String> getCbCentreArrive() { return cbCentreArrive; }

    // =========================================================================
    // ÉCOUTEUR INTERNE BOUTON VALIDER
    // =========================================================================
    public class EcouteurBtnValider implements ActionListener {
    private int compteurItineraire = 1;

    @Override
    public void actionPerformed(ActionEvent e) {
        // 1. Vérification de l'onglet actif
        int indexActif = tabbedPaneDistricts.getSelectedIndex();
        if (indexActif == -1 || indexActif == tabbedPaneDistricts.getTabCount() - 1) {
            JOptionPane.showMessageDialog(Fenetre.this, "Veuillez sélectionner un district valide.");
            return;
        }

        VueDistrict vueActive = (VueDistrict) tabbedPaneDistricts.getComponentAt(indexActif);
        District districtActif = vueActive.getDistrict();
        Graph graphActif = districtActif.getGraphDistrict();

        String nomDepart = (String) cbCentreDepart.getSelectedItem();
        String nomArrivee = (String) cbCentreArrive.getSelectedItem();
        String critere = (String) cbCritere.getSelectedItem();

        if (nomDepart == null || nomArrivee == null || nomDepart.startsWith("Départ") || nomArrivee.startsWith("Arrivée")) {
            JOptionPane.showMessageDialog(Fenetre.this, "Sélection de centres incomplète.");
            return;
        }

        if (nomDepart.equals(nomArrivee)) {
            JOptionPane.showMessageDialog(Fenetre.this, "Le départ et l'arrivée sont identiques.");
            return;
        }

        // 2. Recherche des objets Centres
        Centre centreDepart = null;
        Centre centreArrivee = null;
        for (Centre c : districtActif.getLstCentres()) {
            if (c.getNomCentre().equals(nomDepart)) centreDepart = c;
            if (c.getNomCentre().equals(nomArrivee)) centreArrivee = c;
        }
        if (centreDepart == null || centreArrivee == null) return;

        // 3. Calcul de l'itinéraire via ton AlgoGraph
        AlgoGraph algo = new AlgoGraph(districtActif);
        final Itineraire iti = "durée".equals(critere) ? 
            algo.dijkstraMin(centreDepart, centreArrivee, graphActif) : 
            algo.dijkstraSur(centreDepart, centreArrivee, graphActif);

        if (iti == null || iti.getPath() == null || iti.getPath().getEdgeCount() == 0) {
            JOptionPane.showMessageDialog(Fenetre.this, "❌ Aucun itinéraire trouvé entre ces deux points.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 4. Traçage immédiat du chemin calculé sur la carte
        tracerCheminEnBleu(districtActif, iti);

        // 5. Ajout de la ligne textuelle dans la zone inférieure
        JPanel conteneurItineraire = vueActive.getPanelItineraireContenu();

        // On nettoie le VerticalGlue du bas s'il existe pour ne pas casser le Layout
        if (conteneurItineraire.getComponentCount() > 0) {
            Component dernier = conteneurItineraire.getComponent(conteneurItineraire.getComponentCount() - 1);
            if (dernier instanceof javax.swing.Box.Filler) {
                conteneurItineraire.remove(dernier);
            }
        }

        // Conteneur de l'itinéraire individuel
        JPanel blocUnitaire = new JPanel(new java.awt.GridLayout(2, 1, 2, 2));
        blocUnitaire.setOpaque(true);
        blocUnitaire.setBackground(new Color(25, 23, 23)); // Fond gris très foncé
        blocUnitaire.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 50, 50), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        // Labels textuels
        JLabel lblLigne1 = new JLabel("🚚 Itinéraire #" + (compteurItineraire++) + " (" + critere + ") :");
        lblLigne1.setForeground(new Color(52, 152, 219)); // Titre écrit en bleu
        lblLigne1.setFont(new Font("Inter", Font.BOLD, 14));

        StringBuilder cheminTexte = new StringBuilder();
        java.util.List<Node> listeNoeuds = iti.getPath().getNodePath();
        for (int i = 0; i < listeNoeuds.size(); i++) {
            cheminTexte.append(listeNoeuds.get(i).getId());
            if (i < listeNoeuds.size() - 1) {
                cheminTexte.append(" ➔ ");
            }
        }
        int temps = "durée".equals(critere) ? iti.getDureeMin() : iti.getDureeEstimee();
        cheminTexte.append("  |  ⏱️ ").append(temps).append(" min");

        JLabel lblLigne2 = new JLabel(cheminTexte.toString());
        lblLigne2.setForeground(Color.WHITE);
        lblLigne2.setFont(new Font("Inter", Font.PLAIN, 12));

        blocUnitaire.add(lblLigne1);
        blocUnitaire.add(lblLigne2);

        // --- ECOUTEUR DE CLIC SOURIS (RÉAFFICHAGE EFFECTIF) ---
        blocUnitaire.addMouseListener(new java.awt.event.MouseAdapter() {
            // --- À L'INTÉRIEUR DU MOUSELISTENER DE BLOCUNITAIRE ---
            @Override
            public void mousePressed(MouseEvent evt) {
                // 1. On trace le chemin sur la carte
                tracerCheminEnBleu(districtActif, iti);
                
                // 2. LA CORRECTION : On force TOUS les autres blocs à redevenir transparents
                for (Component comp : conteneurItineraire.getComponents()) {
                    if (comp instanceof JPanel) {
                        JPanel panelLigne = (JPanel) comp;
                        panelLigne.setOpaque(false); // Transparent (le fond noir global prend le relais)
                    }
                }
                
                // 3. LA CORRECTION : On active un fond 100% OPAQUE uniquement sur le bloc cliqué
                blocUnitaire.setOpaque(true); 
                blocUnitaire.setBackground(new Color(31, 58, 85)); // Bleu nuit uni (sans couche alpha/transparence)
                
                // 4. On demande le rafraîchissement propre à Swing
                conteneurItineraire.revalidate();
                conteneurItineraire.repaint();
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                blocUnitaire.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
        });

        // 6. Injection et rafraîchissement final de l'IHM Swing
        conteneurItineraire.add(blocUnitaire);
        conteneurItineraire.add(javax.swing.Box.createVerticalGlue()); // Repousse les blocs vers le haut

        conteneurItineraire.revalidate();
        conteneurItineraire.repaint();

        // Permet au scroll vertical de descendre automatiquement au dernier tracé
        javax.swing.SwingUtilities.invokeLater(() -> {
            blocUnitaire.scrollRectToVisible(blocUnitaire.getBounds());
        });
    }
}
}