package modele;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.graphstream.graph.*;
import org.graphstream.graph.implementations.SingleGraph;

public class District {
    /* Atrributs */
    private String nomDistrict ;
    private Graph graphDistrict ;
    private List<Route> lstRoutes ;
    private List<Centre> lstCentres ;
    


    /* Constructeur */
    public District(String nomDistrict) {
        this.nomDistrict = nomDistrict ;
        this.graphDistrict = new SingleGraph(this.nomDistrict) ;
        this.lstRoutes = new ArrayList<>() ;
        this.lstCentres = new ArrayList<>() ;
    }

    /* Getters */
    public Graph getGraphDistrict(){
        return this.graphDistrict ;
    }

    public String getNomDistrict() {
        return nomDistrict;
    }

    public List<Route> getLstRoutes() {
        return lstRoutes;
    }

    public List<Centre> getLstCentres() {
        return lstCentres;
    }


    /* Charge un district depuis un fichier csv */
    public static District chargerCSV(String cheminFichier){
        District d = new District(cheminFichier) ;

        
        try {
            FileInputStream file = new FileInputStream(cheminFichier) ; 
            
            Scanner sc = new Scanner(file) ;

            List<String> lstLignes = new ArrayList<>() ;

            // Stocker toutes les lignes
            while (sc.hasNextLine()) {
                String ligne = sc.nextLine() ;
                if(!ligne.startsWith("//") && !ligne.isEmpty()){
                    lstLignes.add(ligne) ;
                }
            }
            
            sc.close(); 


            // Creer les centres
            for (String ligne : lstLignes) {
                String[] cols = ligne.split(";") ;

                    String nom = cols[0] ;
                    TypeCentre type = null;
                    switch (cols[1]) {
                        case "M":
                            type = TypeCentre.Maternite ;
                            break;
                        case "O":
                            type  = TypeCentre.Bloc ;
                            break;

                        case "N":
                            type  = TypeCentre.Nutrition ;
                            break;
                    
                        default:
                            // Jsp
                            break;
                    }

                    d.ajouterCentre(nom, type);
            }


            // Creer les routes
            for (int i = 0; i < lstLignes.size(); i++) {
                String cols[] = lstLignes.get(i).split(";") ;

                for (int j = 0; j < lstLignes.size(); j++) {
                    if ((j + 2) < cols.length) {
                        String routes = cols[2 + j].trim() ;
    
                        if (!routes.equals("0") && i < j) {
                            String infos[] = routes.split(",") ;
    
                            if (infos.length == 3) {
                                int fiabilite = Integer.parseInt(infos[0].trim()) ;
                                int distance = Integer.parseInt(infos[1].trim()) ;
                                int duree = Integer.parseInt(infos[2].trim()) ;

                                Centre cA = d.lstCentres.get(i) ;
                                Centre cB = d.lstCentres.get(j) ;
    
                                d.ajouterRoute(cA, cB, fiabilite, distance, duree);
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Fichier introuvable");
            return null ;
        }

        return d ;
    }



    public static District genererAlea(int nbCentres){
        District d = new District("Aleatoire") ;

        // Création des centres
        for(int i = 0; i <  nbCentres; i++){
            String nom = "S" + (i + 1) ;

            // Tirage du type de centre
            // 0, 1, 2 -> Maternite (3/5)
            // 3 -> Bloc operatoire (1/5)
            // 4 -> Centgre de nutrition (1/5)
            int tirageTypeCentre = ent_aleatoire(0, 4) ;
            TypeCentre type ;
            if (tirageTypeCentre <= 2) {
                type = TypeCentre.Maternite ;
            }
            else if (tirageTypeCentre == 3) {
                type = TypeCentre.Bloc ;
            }
            else {
                type = TypeCentre.Nutrition ;
            }
            
            // Ajout du centre
            d.ajouterCentre(nom, type);
        }

        
        // Création des routes 
        for(int i = 0; i < d.lstCentres.size(); i++){
            for(int j = i + 1; j < d.lstCentres.size(); j++){
                // Si le tirage vaut 0 (1/5) -> ajout route
                if (ent_aleatoire(0, 4) == 0) {

                    Centre cA = d.lstCentres.get(i) ;
                    Centre cB = d.lstCentres.get(j) ;

                    int fiabilite = ent_aleatoire(2, 10) ;
                    int distance = ent_aleatoire(10, 50) ;
                    int duree = ent_aleatoire(10, 120) ;

                    d.ajouterRoute(cA, cB, fiabilite, distance, duree);
                }
                
            }
        }


        return d ;
    }


    /* Méthodes d'ajout */
    private void ajouterCentre(String nom, TypeCentre type) {
        Node n = this.graphDistrict.addNode(nom);
        n.setAttribute("ui.label", nom);
        n.setAttribute("type", type.name()); 
        this.lstCentres.add(new Centre(nom, type, n));
    }



    private void ajouterRoute(Centre cA, Centre cB,  int fiabilite, int distance, int duree){
        String edgeId = cA.getNomCentre() + cB.getNomCentre() ;

        Edge e = this.graphDistrict.addEdge(edgeId, cA.getNode(), cB.getNode()) ;

        e.setAttribute("fiabilite", fiabilite);
        e.setAttribute("distance", distance);
        e.setAttribute("duree", duree);

        this.lstRoutes.add(new Route(cA, cB, distance, duree, fiabilite, e)) ;

    }



    /* Méthodes utiles */
    private static int ent_aleatoire(int min, int max){
        return (int) (Math.random() * (max - min + 1) + min) ;
    }

    public int compterParType(TypeCentre type) {
        int count = 0;
        for (Centre c : lstCentres) {
            if (c.getTypeCentre() == type) 
                count++;
        }
        return count;
    }

   
    
}
