package modele;

import org.graphstream.graph.Edge;


public class Route {
    /* Attributs */
    private Centre centreDepart ;
    private Centre centreArrivee ;
    private int distance, duree, fiabilite ;
    private Edge edge ;


    /* Constructeur */
    public Route(Centre centreDepart, Centre centreArrivee, int distance, int duree, int fiabilite, Edge edge){ 
        this.centreDepart = centreDepart;
        this.centreArrivee = centreArrivee;
        this.distance = distance;
        this.duree = duree;
        this.fiabilite = fiabilite;
        this.edge = edge ; 
    }

    /* Getters */
    public Centre getCentreDepart() {
        return centreDepart;
    }

    public Centre getCentreArrivee() {
        return centreArrivee;
    }

    public int getDistance() {
        return distance;
    }

    public int getDuree() {
        return duree;
    }

    public int getFiabilite() {
        return fiabilite;
    }

    public Edge getEdge() {
        return edge;
    }


    public int dureeEstime(){
        return this.duree*(20-this.fiabilite)/10 ;
    }

}
