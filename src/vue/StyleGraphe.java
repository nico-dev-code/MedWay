package vue;

import modele.District;
import modele.Centre;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Node;

public class StyleGraphe {

    public static void appliquer(District district) {

        String css =
            "graph {" +
            "   fill-color: #101727;" +
            "}" +

            "node {" +
            "   size: 25px;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #ffffff;" +
            "   stroke-width: 2px;" +
            "   text-color: white;" +
            "   text-size: 13;" +
            "   text-style: bold;" +
            "   text-alignment: under;" +
            "   text-background-mode: rounded-box;" +
            "   text-background-color: rgba(0,0,0,180);" +
            "   text-padding: 3px;" +
            "}" +

            "node.Maternite {" +
            "   fill-color: #e74c3c;" +
            "}" +

            "node.Bloc {" +
            "   fill-color: #3498db;" +
            "}" +

            "node.Nutrition {" +
            "   fill-color: #2ecc71;" +
            "}" +

            "node.masque {" +
            "   fill-color: rgba(0,0,0,0);" +
            "   stroke-color: rgba(0,0,0,0);" +
            "   text-color: rgba(0,0,0,0);" +
            "   text-background-color: rgba(0,0,0,0);" +
            "}" +

            "edge {" +
            "   fill-color: #888993;" +
            "   size: 2px;" +
            "   text-color: #aaaacc;" +
            "   text-size: 10;" +
            "   text-alignment: along;" +
            "   arrow-size: 8px, 4px;" +
            "}" +

            "edge.risquee {" +
            "   fill-color: #e74c3c;" +
            "   size: 3px;" +
            "}" +

            "node.cheminBleuMaternite {" +
            "   fill-color: #e74c3c;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #f1c40f;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}" +
            "node.cheminBleuBloc {" +
            "   fill-color: #3498db;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #f1c40f;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}" +
            "node.cheminBleuNutrition {" +
            "   fill-color: #2ecc71;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #f1c40f;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}" +
            "edge.cheminBleu {" +
            "   fill-color: #0048ff;" +
            "   size: 6px;" +
            "}" +
            "edge.tourneeViolet {" +
            "   fill-color: #9b59b6;" +
            "   size: 5px;" +
            "}" +
            "node.tourneeVioletMaternite {" +
            "   fill-color: #e74c3c;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #9b59b6;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}" +
            "node.tourneeVioletBloc {" +
            "   fill-color: #3498db;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #9b59b6;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}" +
            "node.tourneeVioletNutrition {" +
            "   fill-color: #2ecc71;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #9b59b6;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}" +
            "edge.tourneeOrange {" +
            "   fill-color: #e67e22;" +
            "   size: 5px;" +
            "}" +
            "node.tourneeOrangeMaternite {" +
            "   fill-color: #e74c3c;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #e67e22;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}" +
            "node.tourneeOrangeBloc {" +
            "   fill-color: #3498db;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #e67e22;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}" +
            "node.tourneeOrangeNutrition {" +
            "   fill-color: #2ecc71;" +
            "   stroke-mode: plain;" +
            "   stroke-color: #e67e22;" +
            "   stroke-width: 4px;" +
            "   size: 30px;" +
            "}";

        district.getGraphDistrict().setAttribute("ui.stylesheet", css);
        district.getGraphDistrict().setAttribute("ui.quality");
        district.getGraphDistrict().setAttribute("ui.antialias");

        // 1. CORRECTION : On force la suppression de TOUS les styles/classes de TOUTES les arêtes (Aller ET Retour)
        for (Edge e : district.getGraphDistrict().getEdgeSet()) {
            e.removeAttribute("ui.style");
            e.setAttribute("ui.class", "routeNeutre");
        }

        // 2. CORRECTION : On force la suppression de TOUS les styles inline sur les nœuds
        for (Node n : district.getGraphDistrict().getNodeSet()) {
            n.removeAttribute("ui.style");
            n.removeAttribute("ui.class");
        }

        // 3. On remet proprement les étiquettes et les icônes de base sur les centres
        for (Centre c : district.getLstCentres()) {
            if (c.getNode() != null) {
                c.getNode().setAttribute("ui.label", c.getNomCentre());
                switch (c.getTypeCentre()) {
                    case Maternite -> c.getNode().setAttribute("ui.class", "Maternite");
                    case Bloc      -> c.getNode().setAttribute("ui.class", "Bloc");
                    case Nutrition -> c.getNode().setAttribute("ui.class", "Nutrition");
                }
            }
        }
    }
}