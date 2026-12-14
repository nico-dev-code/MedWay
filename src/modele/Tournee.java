package modele;

import java.util.ArrayList;
import java.util.List;
import org.graphstream.graph.Path;

public class Tournee {
    private String nomCamion;
    private List<Centre> centresVisites;
    private List<Path> trajetsEmpruntes;
    private int dureeTotale;

    public Tournee(String nomCamion, Centre departInitial) {
        this.nomCamion = nomCamion;
        this.centresVisites = new ArrayList<>();
        this.centresVisites.add(departInitial);
        this.trajetsEmpruntes = new ArrayList<>();
        this.dureeTotale = 0;
    }

    public void ajouterEtape(Centre destination, Path cheminDijkstra, int dureeTrajet) {
        this.centresVisites.add(destination);
        this.trajetsEmpruntes.add(cheminDijkstra);
        this.dureeTotale += dureeTrajet;
    }

    public Centre getPositionActuelle() {
        return centresVisites.get(centresVisites.size() - 1);
    }

    /* Getters */
    public String getNomCamion() {
        return nomCamion;
    }

    public List<Centre> getCentresVisites() {
        return centresVisites;
    }

    public List<Path> getTrajetsEmpruntes() {
        return trajetsEmpruntes;
    }

    public int getDureeTotale() {
        return dureeTotale;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(nomCamion + " (" + dureeTotale + " min) : ");
        for (int i = 0; i < centresVisites.size(); i++) {
            sb.append(centresVisites.get(i).getNomCentre());
            if (i < centresVisites.size() - 1) sb.append(" -> ");
        }
        return sb.toString();
    }
}