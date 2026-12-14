package modele;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Path;

public class Itineraire {
    
    // =========================================================================
    // ATTRIBUTS
    // =========================================================================
    private Path path;
    private int dureeMin;
    private int dureeEstimee;
    private int distanceTotale;
    private double fiabiliteCumulee;

    // =========================================================================
    // CONSTRUCTEUR
    // =========================================================================
    public Itineraire(Path path, int dureeMin, int dureeEstimee) {
        this.path = path;
        this.dureeMin = dureeMin;
        this.dureeEstimee = dureeEstimee;
        
        // Calcul automatique et robuste des métriques réelles du chemin
        this.calcularMetriques() ;
    }

    // =========================================================================
    // LOGIQUE MÉTIER / CALCULS
    // =========================================================================
    private void calcularMetriques() {
        this.distanceTotale = 0;
        this.fiabiliteCumulee = 1.0; 

        if (this.path != null) {
            for (Edge edge : this.path.getEdgePath()) {
                if (edge.hasAttribute("distance")) {
                    this.distanceTotale += ((Number) edge.getAttribute("distance")).intValue();
                } else if (edge.hasAttribute("weight")) {
                    this.distanceTotale += ((Number) edge.getAttribute("weight")).intValue();
                }

                if (edge.hasAttribute("fiabilite")) {
                    double fiab = ((Number) edge.getAttribute("fiabilite")).doubleValue();
                    if (fiab > 1.0) {
                        fiab = fiab / 10.0;
                    }
                    this.fiabiliteCumulee *= fiab;
                }
            }
        }
        
        if (this.fiabiliteCumulee == 1.0 && (this.path == null || this.path.getEdgeCount() == 0)) {
            this.fiabiliteCumulee = 0.0;
        }
    }

    // =========================================================================
    // GETTERS
    // =========================================================================
    public Path getPath() { return path; }
    public int getDureeMin() { return dureeMin; }
    public int getDureeEstimee() { return dureeEstimee; }
    public int getDistance() { return distanceTotale; }
    public double getFiabilite() { return fiabiliteCumulee; }
}