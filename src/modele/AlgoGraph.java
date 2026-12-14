package modele;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.graphstream.algorithm.Dijkstra;
import org.graphstream.graph.*;

public class AlgoGraph {

    // =========================================================================
    // ATTRIBUTS
    // =========================================================================
    private District district;

    // =========================================================================
    // CONSTRUCTEUR
    // =========================================================================
    public AlgoGraph(District district) {
        this.district = district;
    }

    // =========================================================================
    // MÉTHODES DIJKSTRA (TRAJETS UNITAIRES)
    // =========================================================================
    
    /**
     * Calcule l'itinéraire le plus rapide en se basant strictement sur le temps ("duree").
     */
    public Itineraire dijkstraMin(Centre centreDepart, Centre centreArrivee, Graph graph) {
        Dijkstra dij = new Dijkstra(Dijkstra.Element.EDGE, null, "duree");
        dij.init(graph);
        dij.setSource(centreDepart.getNode());
        dij.compute();

        Path path = dij.getPath(centreArrivee.getNode());
        int dureeMin = (int) dij.getPathLength(centreArrivee.getNode());
        
        dij.clear(); // Libération des ressources de l'algo

        return new Itineraire(path, dureeMin, dureeMin);
    }

    /**
     * Calcule l'itinéraire le plus sûr en pénalisant fortement les routes dégradées.
     */
    public Itineraire dijkstraSur(Centre centreDepart, Centre centreArrivee, Graph graph) {
        // Application du coefficient de sécurité sur les arrêtes
        for (Route r : district.getLstRoutes()) {
            int dureeEstimee;
            if (r.getFiabilite() <= 2) {
                dureeEstimee = 999; 
            } else {
                dureeEstimee = r.getDuree() * (20 - r.getFiabilite()) / 10;
            }
            r.getEdge().setAttribute("dureeEstimee", dureeEstimee);
        }

        Dijkstra dij = new Dijkstra(Dijkstra.Element.EDGE, null, "dureeEstimee");
        dij.init(graph);
        dij.setSource(centreDepart.getNode());
        dij.compute();

        Path path = dij.getPath(centreArrivee.getNode());
        int dureeEstimeeTotal = (int) dij.getPathLength(centreArrivee.getNode());

        // Récupération de la durée réelle en parallèle pour l'objet Itineraire
        int dureeReellePendantTrajet = 0;
        if (path != null) {
            for (Edge e : path.getEdgePath()) {
                if (e.hasAttribute("duree")) {
                    dureeReellePendantTrajet += ((Number) e.getAttribute("duree")).intValue();
                }
            }
        }

        dij.clear();
        return new Itineraire(path, dureeReellePendantTrajet, dureeEstimeeTotal);
    }

    // =========================================================================
    // ANALYSE COMPARATIVE ET PROXIMITÉ
    // =========================================================================
    public Map<Centre, Double> distancesVers(Centre source) {
        Dijkstra dijkstra = new Dijkstra(Dijkstra.Element.EDGE, null, "distance");
        dijkstra.init(district.getGraphDistrict());
        dijkstra.setSource(source.getNode());
        dijkstra.compute();
 
        Map<Centre, Double> distances = new HashMap<>();
        for (Centre c : district.getLstCentres()) {
            double d = dijkstra.getPathLength(c.getNode());
            distances.put(c, d);
        }
        dijkstra.clear();
        return distances;
    }

    public Map<Centre, Double> dureesVers(Centre source) {
        Dijkstra dijkstra = new Dijkstra(Dijkstra.Element.EDGE, null, "duree");
        dijkstra.init(district.getGraphDistrict());
        dijkstra.setSource(source.getNode());
        dijkstra.compute();
 
        Map<Centre, Double> durees = new HashMap<>();
        for (Centre c : district.getLstCentres()) {
            double d = dijkstra.getPathLength(c.getNode());
            durees.put(c, d);
        }
        dijkstra.clear();
        return durees;
    }

    public Centre plusProcheParType(Centre source, TypeCentre type) {
        Map<Centre, Double> durees = dureesVers(source);
        Centre plusProche = null;
        double minDuree = Double.MAX_VALUE;
 
        for (Centre c : district.getLstCentres()) {
            if (c.equals(source)) continue;
            if (c.getTypeCentre() != type) continue;
            double d = durees.get(c);
            if (d < minDuree) {
                minDuree = d;
                plusProche = c;
            }
        }
        return plusProche;
    }

    // =========================================================================
    // ALGORITHMES DE TOURNÉES (GLOUTON)
    // =========================================================================
    public Tournee tourneeGlouton1Camion(TypeCentre typeFiltre) {
        Centre depart = district.getLstCentres().get(0);
        Tournee tournee = new Tournee("Camion 1", depart);

        List<Centre> aLivrer = new ArrayList<>();
        for (Centre c : district.getLstCentres()) {
            if (!c.equals(depart)) {
                if (typeFiltre == null || c.getTypeCentre() == typeFiltre) {
                    aLivrer.add(c);
                }
            }
        }

        while (!aLivrer.isEmpty()) {
            Centre position = tournee.getPositionActuelle();
            Centre plusProche = null;
            int dureePlusProche = Integer.MAX_VALUE;
            Itineraire itiPlusProche = null;

            for (Centre c : aLivrer) {
                Itineraire iti = dijkstraMin(position, c, district.getGraphDistrict());
                if (iti != null && iti.getPath() != null) {
                    int duree = iti.getDureeMin();
                    if (duree < dureePlusProche) {
                        dureePlusProche = duree;
                        plusProche = c;
                        itiPlusProche = iti;
                    }
                }
            }

            if (plusProche != null) {
                tournee.ajouterEtape(plusProche, itiPlusProche.getPath(), dureePlusProche);
                aLivrer.remove(plusProche);
            } else {
                aLivrer.remove(0); // Évite tout blocage infini sur nœud isolé
            }
        }
        return tournee;
    }

    public List<Tournee> tournee2Camions() {
        Centre depart = district.getLstCentres().get(0);

        List<Centre> aLivrer = new ArrayList<>();
        for (Centre c : district.getLstCentres()) {
            if (!c.equals(depart)) {
                aLivrer.add(c);
            }
        }

        List<Centre> ordreGlouton = new ArrayList<>();
        List<Centre> restants = new ArrayList<>(aLivrer);
        Centre courant = depart;

        while (!restants.isEmpty()) {
            Centre plusProche = null;
            int dureePlusProche = Integer.MAX_VALUE;

            for (Centre c : restants) {
                Itineraire iti = dijkstraMin(courant, c, district.getGraphDistrict());
                if (iti != null && iti.getPath() != null) {
                    int duree = iti.getDureeMin();
                    if (duree < dureePlusProche) {
                        dureePlusProche = duree;
                        plusProche = c;
                    }
                }
            }

            if (plusProche != null) {
                ordreGlouton.add(plusProche);
                restants.remove(plusProche);
                courant = plusProche;
            } else {
                restants.remove(0);
            }
        }

        Tournee t1 = new Tournee("Camion 1", depart);
        Tournee t2 = new Tournee("Camion 2", depart);

        for (int i = 0; i < ordreGlouton.size(); i++) {
            Centre dest = ordreGlouton.get(i);
            if (i % 2 == 0) {
                Centre pos = t1.getPositionActuelle();
                Itineraire iti = dijkstraMin(pos, dest, district.getGraphDistrict());
                if (iti != null && iti.getPath() != null) {
                    t1.ajouterEtape(dest, iti.getPath(), iti.getDureeMin());
                }
            } else {
                Centre pos = t2.getPositionActuelle();
                Itineraire iti = dijkstraMin(pos, dest, district.getGraphDistrict());
                if (iti != null && iti.getPath() != null) {
                    t2.ajouterEtape(dest, iti.getPath(), iti.getDureeMin());
                }
            }
        }

        List<Tournee> resultat = new ArrayList<>();
        resultat.add(t1);
        resultat.add(t2);
        return resultat;
    }
}