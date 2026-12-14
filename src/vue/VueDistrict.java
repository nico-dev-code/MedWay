package vue;


import org.graphstream.ui.view.View;
import org.graphstream.ui.view.Viewer;

import java.awt.*;
import java.awt.event.MouseAdapter;
import javax.swing.*;
import modele.Centre;
import modele.District;
import org.graphstream.ui.view.ViewerListener;
import org.graphstream.ui.view.ViewerPipe;
import org.graphstream.ui.graphicGraph.GraphicElement;

import java.util.EnumSet;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;

import org.graphstream.ui.view.util.DefaultMouseManager;


public class VueDistrict extends JPanel {
    private District district;
    private JFrame frame;

    private JLabel lblMaternite;
    private JLabel lblBloc;
    private JLabel lblNutrition;
        
    private JPanel panelItineraireContenu; 

    public VueDistrict(JFrame parentFrame, District district) {
        this.frame    = parentFrame;
        this.district = district;

        this.setLayout(new BorderLayout());
        this.setBackground(new Color(20, 20, 20));

        this.afficherDistrict();
        this.construirePanelCompteurs();
    }

    private void afficherDistrict() {
        

        StyleGraphe.appliquer(district);
        Viewer viewer = district.getGraphDistrict().display(false);
        viewer.enableAutoLayout();
        View view = viewer.addDefaultView(false);

        view.setMouseManager(new DefaultMouseManager() {
    
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    GraphicElement el = view.findNodeOrSpriteAt(e.getX(), e.getY());
                    if (el != null) {
                        String idNode = el.getId();
                        Centre centreClique = null;
                        for (Centre c : district.getLstCentres()) {
                            if (c.getNomCentre().equals(idNode)) {
                                centreClique = c;
                            }
                        }
                        if (centreClique != null) {
                            final Centre centreAxe = centreClique;
                            SwingUtilities.invokeLater(() -> {
                                new InfoBulle(frame, centreAxe, district);
                            });
                        }
                    }
                } else {
                    super.mousePressed(e);
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                // On ignore le drag sur clic droit pour éviter le NullPointerException
                if (!SwingUtilities.isRightMouseButton(e)) {
                    super.mouseDragged(e);
                }
            }
        });

        JPanel panelCarte = new JPanel(new BorderLayout());
        panelCarte.add((Component) view, BorderLayout.CENTER);
        this.add(panelCarte, BorderLayout.CENTER);

        JPanel panelItineraireEnCours = new JPanel(new BorderLayout());
        panelItineraireEnCours.setBackground(new Color(13, 11, 11)); 
        
        panelItineraireEnCours.setPreferredSize(new Dimension(0, 180));

        panelItineraireEnCours.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(76, 76, 76)), 
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JPanel panelEnteteItineraire = new JPanel(new BorderLayout());
        panelEnteteItineraire.setOpaque(false);
        panelEnteteItineraire.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0)); 

        JLabel lblTitreItineraire = new JLabel("Itinéraires en cours :");
        lblTitreItineraire.setFont(new Font("Inter", Font.BOLD, 18));
        lblTitreItineraire.setForeground(Color.WHITE);

        JButton btnVider = new JButton("Vider la liste");
        btnVider.setFont(new Font("Inter", Font.PLAIN, 11));
        btnVider.setForeground(Color.LIGHT_GRAY);
        btnVider.setBackground(new Color(40, 40, 40));
        btnVider.setFocusPainted(false);
        btnVider.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));

        panelEnteteItineraire.add(lblTitreItineraire, BorderLayout.WEST);
        panelEnteteItineraire.add(btnVider, BorderLayout.EAST);

        panelItineraireContenu = new JPanel();
        panelItineraireContenu.setLayout(new javax.swing.BoxLayout(panelItineraireContenu, javax.swing.BoxLayout.Y_AXIS));
        panelItineraireContenu.setOpaque(false);

        JScrollPane jspItineraires = new JScrollPane(panelItineraireContenu);
        jspItineraires.setOpaque(false);
        jspItineraires.getViewport().setOpaque(false);
        jspItineraires.setBorder(BorderFactory.createEmptyBorder());
        
        jspItineraires.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        jspItineraires.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        panelItineraireEnCours.add(panelEnteteItineraire, BorderLayout.NORTH);
        panelItineraireEnCours.add(jspItineraires, BorderLayout.CENTER);

        this.add(panelItineraireEnCours, BorderLayout.SOUTH);

        btnVider.addActionListener(e -> {
            // 1. On vide la liste textuelle du bas
            panelItineraireContenu.removeAll();
            
            // 2. On appelle notre méthode StyleGraphe mise à jour (qui va reset le EdgeSet et NodeSet)
            StyleGraphe.appliquer(district);
            
            // 3. On redessine Swing
            panelItineraireContenu.revalidate();
            panelItineraireContenu.repaint();
        });
    }


    private void construirePanelCompteurs() {
        JPanel panelCompteurs = new JPanel();
        panelCompteurs.setLayout(new FlowLayout(FlowLayout.LEFT));
        panelCompteurs.setBackground(new Color(40, 40, 40)); // Un gris sombre élégant
        panelCompteurs.setForeground(Color.WHITE);

        // Initialisation propre
        lblMaternite = new JLabel("Maternités : 0");
        lblBloc = new JLabel("Blocs : 0");
        lblNutrition = new JLabel("Nutritions : 0");


        // Police un peu plus stylée
        Font f = new Font("SansSerif", Font.BOLD, 14);
        lblMaternite.setFont(f);
        lblBloc.setFont(f);
        lblNutrition.setFont(f);

        // Stylisation rapide pour que ça soit lisible
        for (JLabel lbl : new JLabel[]{lblBloc, lblMaternite, lblNutrition}) {
            lbl.setForeground(Color.WHITE);
            panelCompteurs.add(lbl);
        }

        this.add(panelCompteurs, BorderLayout.NORTH);
        mettreAJourCompteurs(); // Initialisation
    }


    private void mettreAJourCompteurs() {
        int m = 0, b = 0, n = 0;
        for (Centre c : district.getLstCentres()) {
            switch (c.getTypeCentre()) {
                case Maternite -> m++;
                case Bloc      -> b++;
                case Nutrition -> n++;
            }
        }
        lblMaternite.setText("Maternités : " + m);
        lblBloc.setText("Blocs : " + b);
        lblNutrition.setText("Nutritions : " + n);

        lblMaternite.setForeground(new Color(231, 76, 60));
        lblBloc.setForeground(new Color(52, 152, 219));
        lblNutrition.setForeground(new Color(46, 204, 113));
    }


    public District getDistrict() {
        return this.district;
    }

    public JPanel getPanelItineraireContenu() {
        return this.panelItineraireContenu;
    }
}