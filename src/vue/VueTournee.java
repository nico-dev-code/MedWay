package vue;


import modele.*;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Node;
import org.graphstream.graph.Path;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class VueTournee extends JPanel {

    // =========================================================================
    // ATTRIBUTS
    // =========================================================================
    private boolean estDeroule = true;
    private JLabel lblTitre;
    private JPanel panelContenu;
    private JComboBox<String> cbNbCamions;   
    private JComboBox<String> cbTypeFiltre;  
    private JButton btnCalculer;
    private JTabbedPane tabbedPane;

    // =========================================================================
    // CONSTRUCTEUR
    // =========================================================================
    public VueTournee(JTabbedPane tabbedPane) {
        this.tabbedPane = tabbedPane;

        this.setBackground(new Color(13, 11, 11));
        this.setLayout(new GridBagLayout());
        this.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        this.construireInterface();
        this.initEcouteurs();
    }

    // =========================================================================
    // INTERFACE GRAPHIQUE
    // =========================================================================
    private void construireInterface() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1.0;

        lblTitre = new JLabel("Tournée de véhicule(s)  ▼");
        lblTitre.setForeground(Color.WHITE);
        lblTitre.setFont(new Font("Jost", Font.PLAIN, 16));
        add(lblTitre, gc);

        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setPreferredSize(new Dimension(1, 1));
        sep.setForeground(Color.WHITE);
        gc.gridy++;
        gc.insets = new Insets(8, 0, 8, 0);
        add(sep, gc);

        panelContenu = new JPanel(new GridBagLayout());
        panelContenu.setBackground(new Color(13, 11, 11));

        GridBagConstraints gcF = new GridBagConstraints();
        gcF.fill = GridBagConstraints.HORIZONTAL;
        gcF.insets = new Insets(6, 5, 6, 5);
        gcF.weightx = 1.0;

        Font fontComp = new Font("Inter", Font.PLAIN, 14);
        Color fondStyle = new Color(76, 76, 76);

        cbNbCamions = new JComboBox<>(new String[]{"1 camion", "2 camions"});
        cbNbCamions.setBackground(fondStyle);
        cbNbCamions.setForeground(Color.WHITE);
        cbNbCamions.setFont(fontComp);
        gcF.gridx = 0; gcF.gridy = 0; gcF.gridwidth = 2;
        panelContenu.add(cbNbCamions, gcF);

        cbTypeFiltre = new JComboBox<>(new String[]{"Tous", "Maternite", "Bloc", "Nutrition"});
        cbTypeFiltre.setBackground(fondStyle);
        cbTypeFiltre.setForeground(Color.WHITE);
        cbTypeFiltre.setFont(fontComp);
        gcF.gridy = 1;
        panelContenu.add(cbTypeFiltre, gcF);

        btnCalculer = new JButton("Calculer la tournée");
        btnCalculer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCalculer.setForeground(new Color(46, 204, 113));
        btnCalculer.setBackground(fondStyle);
        btnCalculer.setFocusPainted(false);
        gcF.gridy = 2;
        panelContenu.add(btnCalculer, gcF);

        gc.gridy++;
        gc.insets = new Insets(0, 0, 0, 0);
        add(panelContenu, gc);
    }

    private void initEcouteurs() {
        lblTitre.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                estDeroule = !estDeroule;
                panelContenu.setVisible(estDeroule);
                lblTitre.setText(estDeroule ? "Tournée de véhicule(s)  ▼" : "Tournée de véhicule(s)  ►");
                SwingUtilities.getWindowAncestor(VueTournee.this).pack();
            }
        });

        cbNbCamions.addItemListener(e -> cbTypeFiltre.setEnabled(cbNbCamions.getSelectedIndex() == 0));
        btnCalculer.addActionListener(e -> lancerTournee());
    }

    private void lancerTournee() {
        int index = tabbedPane.getSelectedIndex();
        if (index < 0 || index >= tabbedPane.getTabCount() - 1) return;

        Component comp = tabbedPane.getComponentAt(index);
        if (!(comp instanceof VueDistrict)) return;

        VueDistrict vueDistrict = (VueDistrict) comp;
        District district = vueDistrict.getDistrict();

        AlgoGraph algo = new AlgoGraph(district);
        boolean deuxCamions = cbNbCamions.getSelectedIndex() == 1;

        if (deuxCamions) {
            List<Tournee> tournees = algo.tournee2Camions();
            configurerConteneurTournee(district, tournees, vueDistrict);
        } else {
            String typeChoisi = (String) cbTypeFiltre.getSelectedItem();
            TypeCentre filtre = "Tous".equals(typeChoisi) ? null : TypeCentre.valueOf(typeChoisi);
            Tournee tournee = algo.tourneeGlouton1Camion(filtre);
            configurerConteneurTournee(district, List.of(tournee), vueDistrict);
        }
    }

    /// =========================================================================
    // INTÉGRATION DE LA TOURNÉE DANS LA LISTE NORMALE DES ITINÉRAIRES via toString()
    // =========================================================================
    private void configurerConteneurTournee(District district, List<Tournee> tournees, VueDistrict vueDistrict) {
        // Trace immédiatement la tournée visuellement sur la carte
        tracerTournee(district, tournees);

        JPanel conteneurItineraire = vueDistrict.getPanelItineraireContenu();

        // On crée un bloc global pour ce calcul de tournée(s)
        JPanel blocTourneeGlobal = new JPanel();
        blocTourneeGlobal.setLayout(new BoxLayout(blocTourneeGlobal, BoxLayout.Y_AXIS));
        blocTourneeGlobal.setOpaque(false);

        // Définition d'une taille fixe stricte pour chaque bloc unitaire (ex: 340px de large, 75px de haut)
        Dimension tailleFixeCamion = new Dimension(340, 75);

        // Pour chaque camion calculé, on génère un sous-bloc utilisant son toString()
        for (Tournee t : tournees) {
            JPanel sousBlocCamion = new JPanel(new BorderLayout());
            sousBlocCamion.setOpaque(true);
            sousBlocCamion.setBackground(new Color(25, 23, 23));
            sousBlocCamion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 1), // Bordure verte pour distinguer les tournées
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));

            // ── FORCE LA TAILLE CONSTANTE DU BLOC ───────────────────────────────
            sousBlocCamion.setPreferredSize(tailleFixeCamion);
            sousBlocCamion.setMinimumSize(tailleFixeCamion);
            sousBlocCamion.setMaximumSize(tailleFixeCamion);
            // ────────────────────────────────────────────────────────────────────

            // Utilisation directe du toString() de la classe Tournee
            JLabel lblDetails = new JLabel(t.toString());
            lblDetails.setForeground(Color.WHITE);
            lblDetails.setFont(new Font("Inter", Font.PLAIN, 12));
            sousBlocCamion.add(lblDetails, BorderLayout.CENTER);

            // Gestion de la sélection interactive au clic
            sousBlocCamion.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    tracerTournee(district, tournees);
                    sousBlocCamion.setBackground(new Color(46, 204, 113, 40));
                    vueDistrict.revalidate();
                    vueDistrict.repaint();
                }
            });

            // Ajout d'un petit espace entre les camions si nécessaire
            if (tournees.indexOf(t) > 0) {
                blocTourneeGlobal.add(Box.createVerticalStrut(5));
            }
            blocTourneeGlobal.add(sousBlocCamion);
        }

        // Ajout d'une marge de séparation globale sous le bloc de tournée
        blocTourneeGlobal.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        // Insertion dans la liste générale au même niveau que les itinéraires standard
        conteneurItineraire.add(blocTourneeGlobal);
        conteneurItineraire.revalidate();
        conteneurItineraire.repaint();

        // Scroll automatique vers le bas pour voir l'élément fraîchement ajouté
        SwingUtilities.invokeLater(() -> {
            blocTourneeGlobal.scrollRectToVisible(blocTourneeGlobal.getBounds());
        });
    }

    private void tracerTournee(District district, List<Tournee> tournees) {
        // 1. On remet d'abord le graphe à zéro avec le style de base
        StyleGraphe.appliquer(district); 

        for (int i = 0; i < tournees.size(); i++) {
            Tournee t = tournees.get(i);
            
            // On alterne entre le style Violet et Orange selon l'index du camion
            String nomClasseVehicule = (i % 2 == 0) ? "Violet" : "Orange";

            for (Path path : t.getTrajetsEmpruntes()) {
                if (path == null) continue;
                
                // 2. Pour les arêtes : on applique la classe (ex: tourneeViolet)
                for (Edge e : path.getEdgePath()) {
                    e.setAttribute("ui.class", "tournee" + nomClasseVehicule);
                }
                
                // 3. Pour les nœuds : on combine le véhicule et le type de centre
                for (Node n : path.getNodePath()) {
                    Object type = n.getAttribute("type");
                    if ("Maternite".equals(type)) {
                        n.setAttribute("ui.class", "tournee" + nomClasseVehicule + "Maternite");
                    } else if ("Bloc".equals(type)) {
                        n.setAttribute("ui.class", "tournee" + nomClasseVehicule + "Bloc");
                    } else if ("Nutrition".equals(type)) {
                        n.setAttribute("ui.class", "tournee" + nomClasseVehicule + "Nutrition");
                    }
                }
            }
        }
    }
}