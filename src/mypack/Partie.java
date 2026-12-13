package mypack;

import java.util.*;

public class Partie {
    private Boolean avecTactiques;
    private int modeDeJeu;
    private Joueur joueur1;
    private Joueur joueur2;
    private FabriqueCartes fabrique;
    private List<Borne> listeBornes;
    private TasDeCartes piocheClan;
    private TasDeCartes piocheTactique;
    private TasDeCartes defausse;
    private int numeroTour;

    public Partie(Boolean avecTactiques, Boolean avecIa, int modeDeJeu) { //WIP
        this.avecTactiques = avecTactiques;
        this.modeDeJeu = modeDeJeu;
        this.joueur1 = joueur1;
        this.joueur2 = joueur2;
        this.fabrique = new FabriqueCartes();
        this.listeBornes = new ArrayList<Borne>();
        this.piocheClan = new TasDeCartes();
        this.piocheTactique = new TasDeCartes();
        this.defausse = new TasDeCartes();
        this.numeroTour = 0;
    }
    //private GestionnaireSauvegarde gestionnaireSauvegarde;

}	
 