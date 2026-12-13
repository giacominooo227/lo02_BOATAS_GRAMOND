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

    public Partie(EtatPartie etat, Vue vue, FabriqueCartes fabrique) {//TODO: définir etat partie
        this.avecTactiques = etat.getAvecTactiques();
        this.modeDeJeu = etat.getModeDeJeu();
        this.joueur1 = etat.getJoueur1();
        this.joueur2 = etat.getJoueur2();
        this.fabrique = fabrique;
        this.listeBornes = etat.getListeBornes();
        this.piocheClan = etat.getPiocheClan();
        this.piocheTactique = etat.getPiocheTactique();
        this.defausse = etat.getDefausse();
        this.numeroTour = etat.getNumeroTour();
    }
    //private GestionnaireSauvegarde gestionnaireSauvegarde;

    public boolean executerCommande(Commande cmd) {

    }

    public void verifierFinPartie() {

    }

    public EtatPartie getEtatPartie() {
        return new EtatPartie(avecTactiques, modeDeJeu, joueur1, joueur2, listeBornes, piocheClan, piocheTactique, defausse, numeroTour);
    }

    public int getModeDeJeu() {
        return modeDeJeu;
    }

    public Joueur getJoueurByInt(int id) {
        switch (id){
            case 1: return joueur1;
            case 2: return joueur2;
            default: return null;
        }
    }

    public TasDeCartes getPiocheClan() {
        return piocheClan;
    }

    public TasDeCartes getPiocheTactique() {
        return piocheTactique;
    }

    private void distribuerCartes() {
        // Distribuer les cartes aux joueurs et aux bornes
    }

    public int revendiquerBorne(int indexBorne) {
        // Logique pour revendiquer une borne
    }

}	
 