package mypack;

public class Cible {
    private Borne borneActuelle;
    private Borne borneDest;
    private Carte carteVisee;

    public Cible(Borne borneActuelle, Borne borneDest, Carte carteVisee) {
        this.borneActuelle = borneActuelle;
        this.borneDest = borneDest;
        this.carteVisee = carteVisee;
    }

    // Getters and setters
    public Borne getBorneActuelle() {
        return borneActuelle;
    }

    public void setBorneActuelle(Borne borneActuelle) {
        this.borneActuelle = borneActuelle;
    }

    public Borne getBorneDest() {
        return borneDest;
    }

    public void setBorneDest(Borne borneDest) {
        this.borneDest = borneDest;
    }

    public Carte getCarteVisee() {
        return carteVisee;
    }

    public void setCarteVisee(Carte carteVisee) {
        this.carteVisee = carteVisee;
    }
}
