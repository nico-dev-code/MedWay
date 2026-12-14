package vue;

import modele.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class InfoBulle extends JDialog {

    private Centre    centre;
    private District  district;
    private AlgoGraph algo;

    public InfoBulle(JFrame parent, Centre centre, District district) {
        super(parent, "Informations - " + centre.getNomCentre(), true);
        this.centre   = centre;
        this.district = district;
        this.algo     = new AlgoGraph(district);
        this.setPreferredSize(new Dimension(820, 550));

        this.setLayout(new BorderLayout(10, 10));
        this.getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        this.add(creerPanelEntete(), BorderLayout.NORTH);
        this.add(creerPanelTables(), BorderLayout.CENTER);

        this.pack();
        this.setLocationRelativeTo(parent);
        this.setResizable(true);
        this.setVisible(true);
    }

    // ===== En-tête =====
    private JPanel creerPanelEntete() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(3, 5, 3, 5);
        gc.gridx = 0;
        gc.gridy = 0;

        panel.add(new JLabel("Centre : " + centre.getNomCentre()), gc);
        gc.gridy++;
        panel.add(new JLabel("Type : " + centre.getTypeCentre()), gc);
        gc.gridy++;

        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(8, 5, 8, 5);
        panel.add(new JSeparator(), gc);
        gc.gridy++;
        gc.fill = GridBagConstraints.NONE;
        gc.insets = new Insets(3, 5, 3, 5);

        for (TypeCentre type : TypeCentre.values()) {
            Centre plusProche = trouverPlusProche(type);
            if (plusProche != null && !plusProche.equals(centre)) {
                Itineraire itMin = algo.dijkstraMin(centre, plusProche, district.getGraphDistrict());
                Itineraire itSur = algo.dijkstraSur(centre, plusProche, district.getGraphDistrict());

                int dureeMin    = (itMin != null) ? itMin.getDureeMin()    : -1;
                int dureeEstime = (itSur != null) ? itSur.getDureeEstimee() : -1;

                String texte = "Plus proche " + type + " : "
                        + plusProche.getNomCentre()
                        + "  |  Durée min : " + dureeMin + " min"
                        + "  |  Durée estimée : " + dureeEstime + " min";

                panel.add(new JLabel(texte), gc);
                gc.gridy++;
            }
        }

        return panel;
    }

    // ===== Tables =====
    private JPanel creerPanelTables() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.setBackground(Color.WHITE);

        Map<TypeCentre, Color> couleurs = new HashMap<>();
        couleurs.put(TypeCentre.Maternite, new Color(255, 220, 210));
        couleurs.put(TypeCentre.Bloc,      new Color(210, 230, 255));
        couleurs.put(TypeCentre.Nutrition, new Color(210, 255, 215));

        JScrollPane scrollDistances = new JScrollPane(creerSectionTables("Distances aux", couleurs, false));
        scrollDistances.setPreferredSize(new Dimension(390, 400));
        scrollDistances.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollDistances.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JScrollPane scrollDurees = new JScrollPane(creerSectionTables("Durées vers", couleurs, true));
        scrollDurees.setPreferredSize(new Dimension(390, 400));
        scrollDurees.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollDurees.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        panel.add(scrollDistances);
        panel.add(scrollDurees);

        return panel;
    }

    private JPanel creerSectionTables(String titreSection,
                                       Map<TypeCentre, Color> couleurs,
                                       boolean duree) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        for (TypeCentre type : TypeCentre.values()) {
            List<Centre> centresDuType = getCentresParType(type);

            if (!centresDuType.isEmpty()) {
                String colTitre = duree ? "Durée min (min)" : "Distance (km)";
                DefaultTableModel model = new DefaultTableModel(
                    new Object[]{titreSection + " " + type, "Id", colTitre}, 0
                ) {
                    public boolean isCellEditable(int r, int c) { return false; }
                };

                // Trier par valeur croissante
                centresDuType.sort((a, b) -> {
                    int va = duree ? getDuree(a) : getDistance(a);
                    int vb = duree ? getDuree(b) : getDistance(b);
                    return Integer.compare(va, vb);
                });

                for (Centre c : centresDuType) {
                    // On n'affiche pas le centre lui-même
                    // et on n'affiche pas les centres inaccessibles
                    if (!c.equals(centre)) {
                        int valeur = duree ? getDuree(c) : getDistance(c);
                        if (valeur != Integer.MAX_VALUE) {
                            model.addRow(new Object[]{"", c.getNomCentre(), valeur});
                        }
                    }
                }

                JTable table = new JTable(model);
                table.setRowHeight(24);
                table.setFont(new Font("Inter", Font.PLAIN, 13));
                table.getTableHeader().setFont(new Font("Inter", Font.BOLD, 13));
                table.getTableHeader().setBackground(couleurs.get(type));
                table.setShowGrid(false);
                table.setIntercellSpacing(new Dimension(0, 0));
                // Fixer les largeurs de colonnes
                table.getColumnModel().getColumn(0).setPreferredWidth(160); // "Distances aux..."
                table.getColumnModel().getColumn(1).setPreferredWidth(80);  // "Id"
                table.getColumnModel().getColumn(2).setPreferredWidth(120); // valeur
                table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

                table.setDefaultRenderer(Object.class,
                    new javax.swing.table.DefaultTableCellRenderer() {
                        public Component getTableCellRendererComponent(
                                JTable t, Object val, boolean sel,
                                boolean foc, int row, int col) {
                            super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                            if (row % 2 == 0) {
                                setBackground(Color.WHITE);
                            } else {
                                setBackground(new Color(245, 245, 245));
                            }
                            return this;
                        }
                    });

                panel.add(table.getTableHeader());
                panel.add(table);
                panel.add(Box.createVerticalStrut(10));
            }
        }

        return panel;
    }

    // ===== Utilitaires =====

    private Centre trouverPlusProche(TypeCentre type) {
        Centre plusProche = null;
        int dureeMin = Integer.MAX_VALUE;

        for (Centre c : district.getLstCentres()) {
            if (!c.equals(centre) && c.getTypeCentre() == type) {
                int d = getDuree(c);
                if (d < dureeMin) {
                    dureeMin   = d;
                    plusProche = c;
                }
            }
        }
        return plusProche;
    }

    private int getDuree(Centre cible) {
        Itineraire it = algo.dijkstraMin(centre, cible, district.getGraphDistrict());
        int resultat = Integer.MAX_VALUE;
        if (it != null && it.getPath() != null) {
            resultat = it.getDureeMin();
        }
        return resultat;
    }

    private int getDistance(Centre cible) {
        org.graphstream.algorithm.Dijkstra dij =
            new org.graphstream.algorithm.Dijkstra(
                org.graphstream.algorithm.Dijkstra.Element.EDGE, null, "distance");
        dij.init(district.getGraphDistrict());
        dij.setSource(centre.getNode());
        dij.compute();

        double dist = dij.getPathLength(cible.getNode());
        dij.clear();

        int resultat = Integer.MAX_VALUE;
        if (dist != Double.MAX_VALUE && dist >= 0) {
            resultat = (int) dist;
        }
        return resultat;
    }

    private List<Centre> getCentresParType(TypeCentre type) {
        List<Centre> result = new ArrayList<>();
        for (Centre c : district.getLstCentres()) {
            if (c.getTypeCentre() == type) {
                result.add(c);
            }
        }
        return result;
    }
}