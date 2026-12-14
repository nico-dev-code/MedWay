package modele;

import java.lang.reflect.Type;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleNode;




public class Centre {

    /* Attributs */
    private String nomCentre ;
    private TypeCentre typeCentre ;
    private Node node ; 


    /* Constructeur */
    public Centre(String nomCentre, TypeCentre typeCentre, Node node) {
        this.nomCentre = nomCentre;
        this.typeCentre = typeCentre;
        this.node = node ;
    }


    /* Getters */
    public String getNomCentre() {
        return nomCentre;
    }

    public TypeCentre getTypeCentre() {
        return typeCentre;
    }

    public Node getNode() {
        return node;
    }


    /* Equals */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Centre) {
            Centre centre = (Centre) obj;
            return this.nomCentre.equals(centre.getNomCentre());
        }
        else
            return false;
    }

    /* ToString */
    @Override
    public String toString() {
        return "Centre: " + nomCentre  ;
    }


    
}
