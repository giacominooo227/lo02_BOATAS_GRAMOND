package mypack;

import java.util.*;

public class Partie {
    private int modeDeJeu;
    private Joueur joueur1;
    private Joueur joueur2;
    private Joueur joueurAFaireJouer;
    private FabriqueCartes fabrique;
    private List<Borne> listeBornes;
    private TasDeCartes piocheClan;
    private TasDeCartes piocheTactique;
    private TasDeCartes defausse;
    private int numeroTour;
    private int maxDeckSize;

    public Partie(Boolean avecIa, int modeDeJeu) {

        this.modeDeJeu = modeDeJeu;

        if (avecIa) {
            this.joueur1 = new Joueur(1,false);
            this.joueur2 = new Joueur(2,true);
        }
        else {
            this.joueur1 = new Joueur(1, false);
            this.joueur2 = new Joueur(2, false);
        }

        this.joueurAFaireJouer = joueur1;
        this.listeBornes = new ArrayList<Borne>();
        this.piocheClan = new TasDeCartes();
        this.piocheTactique = new TasDeCartes();
        this.defausse = new TasDeCartes();
        this.numeroTour = 0;

        switch (modeDeJeu) {
            case 1:
                this.fabrique = new FabriqueCartesStandard();
                this.maxDeckSize = 6;
                for (int i = 1; i <= 54; i++) {
                    this.piocheClan.ajouterCarteHaut(this.fabrique.creerCarte(i));
                }
                this.piocheClan.distribuer(joueur1, joueur2, maxDeckSize);
                break;

            case 2:
                this.fabrique = new FabriqueCartesTactique();
                this.maxDeckSize = 7;
                for (int i = 1; i <= 54; i++) {
                    this.piocheClan.ajouterCarteHaut(this.fabrique.creerCarte(i));
                }
                for (int i = 55; i <= 64; i++) {
                    this.piocheTactique.ajouterCarteHaut(this.fabrique.creerCarte(i));
                }
                this.piocheClan.distribuer(joueur1, joueur2, maxDeckSize);
                break;

            default:
                break;
        }

        for (int i=1;i<=9;i++) {
            this.listeBornes.add(new Borne(i));
        }
    }

    //Constructeur alternatif pour système de chargement de partie
    /*public Partie(EtatPartie etat, Vue vue, FabriqueCartes fabrique) {//TODO: définir etat partie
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
    }*/
    //private GestionnaireSauvegarde gestionnaireSauvegarde;

    public boolean executerCommande(Commande cmd, Vue vue) {
        if (!cmd.estValide(this)) {
            return false;
        }
        else {
            cmd.executer(vue,this);
            switch (this.joueurAFaireJouer.getNumero()) {
                case 1: this.joueurAFaireJouer = joueur2;
                case 2: this.joueurAFaireJouer = joueur1;
            }
            return true;
        }
    }

    public String getPlateauToString() {
        String result = "Plateau\n\n";
        for (int i=0; i < 9; i++) {
            result += this.listeBornes.get(i).getBorneToString() + "\n\n";
        }
        return result;
    }

    //A coder quand le système de sauvegarde sera opérationnel
    /*public EtatPartie getEtatPartie() {
        return new EtatPartie(avecTactiques, modeDeJeu, joueur1, joueur2, listeBornes, piocheClan, piocheTactique, defausse, numeroTour);
    }*/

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

    public TasDeCartes getDefausse() {
        return defausse;
    }

    public void revendiquerBorne(Vue vue,int indexBorne) {
        if (this.listeBornes.get(indexBorne-1).getSideSize(joueur1) >= this.listeBornes.get(indexBorne-1).getMaxSideCapacity() && this.listeBornes.get(indexBorne-1).getSideSize(joueur2) >= this.listeBornes.get(indexBorne-1).getMaxSideCapacity())
        switch (this.listeBornes.get(indexBorne-1).revendiquer()) {
            case 1: vue.say("Borne n°"+indexBorne+" : Renvendiquée par joueur 1");
            case 2: vue.say("Borne n°"+indexBorne+" : Renvendiquée par joueur 2");
            case -1: vue.say("Borne n°"+indexBorne+" : Egalité parfaite !");
            default: vue.say("Borne n°"+indexBorne+" : Aucun vainqueur");
        }
    }
    
    public boolean verifierFinPartie(Vue vue) {
        Borne b1 = null;
        Borne b2 = null;
        Borne b3 = null;
        int bornesJ1 = 0;
        int bornesJ2 = 0;
        for (int i=0;i<7;i++) {
            b1 = this.listeBornes.get(i);
            b2 = this.listeBornes.get(i+1);
            b3 = this.listeBornes.get(i+2);
            if (b1.getProprietaire() == b2.getProprietaire() && b2.getProprietaire() == b3.getProprietaire()) {
                vue.say("Victoire ! Le joueur "+b1.getProprietaire()+" possède 3 bornes côte à côte !");
                return true;
            }
        }
        for (int i=0;i<9;i++) {
            switch (this.listeBornes.get(i).getProprietaire().getNumero()) {
                case 1:bornesJ1++;
                case 2:bornesJ2++;
                default:
            }
            if (bornesJ1 >= 5) {
                vue.say("Victoire ! Le joueur "+1+" possède 5 bornes !");
                return true;
            }
            else if (bornesJ2 >= 5) {
                vue.say("Victoire ! Le joueur "+1+" possède 5 bornes !");
                return true;
            }
        }
        return false;
    }

    public Borne getBorneByID(int id) {
        if (id > 0 && id <= 9) {return this.listeBornes.get(id-1);}
        else {return null;}
    }

}	
 