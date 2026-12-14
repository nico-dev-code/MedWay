package vue;

import javax.swing.ImageIcon;
import javax.swing.JLabel;


public class VueLogo extends JLabel{

    private String s ;

    public VueLogo(String s){
        this.s = s ;

        if (s.equals("Medway")) {
            java.net.URL imageURL = getClass().getResource("../images/logo_medway.png");
            
            if (imageURL != null) {
                ImageIcon icone = new ImageIcon(imageURL);
                this.setIcon(icone);
            } else {
                this.setText("[ " + s + " ]"); 
                System.err.println("Erreur : Impossible de charger l'image /images/icone" + s + ".png");
            }
        }
        else{
            java.net.URL imageURL = getClass().getResource("../images/icone_" + s + ".png");
            
            if (imageURL != null) {
                ImageIcon icone = new ImageIcon(imageURL);
                this.setIcon(icone);
            } else {
                this.setText("[ " + s + " ]"); 
                System.err.println("Erreur : Impossible de charger l'image /images/icone" + s + ".png");
            }
        }
            

    }

    public String getCentre(){
        return this.s ;
    }
}
