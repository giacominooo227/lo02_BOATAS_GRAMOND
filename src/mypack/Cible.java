package mypack;

/**
 * Ce que vise une carte jouée. Selon la carte, certains champs restent à null.
 */
public class Cible {

    private Borne borneActuelle;
    private Borne borneDest;
    private Carte carteVisee;

    /**
     * Construit une cible.
     *
     * @param borneActuelle borne où se trouve la carte visée (ruses), sinon null
     * @param borneDest     borne de destination, sinon null
     * @param carteVisee    carte déplacée ou défaussée, sinon null
     */
    public Cible(Borne borneActuelle, Borne borneDest, Carte carteVisee) {
        this.borneActuelle = borneActuelle;
        this.borneDest = borneDest;
        this.carteVisee = carteVisee;
    }

    /**
     * Borne de départ.
     *
     * @return la borne, ou null
     */
    public Borne getBorneActuelle() {
        return borneActuelle;
    }

    /**
     * Borne de destination.
     *
     * @return la borne, ou null
     */
    public Borne getBorneDest() {
        return borneDest;
    }

    /**
     * Carte visée.
     *
     * @return la carte, ou null
     */
    public Carte getCarteVisee() {
        return carteVisee;
    }

    /**
     * Change la borne de départ.
     *
     * @param borneActuelle nouvelle borne de départ
     */
    public void setBorneActuelle(Borne borneActuelle) {
        this.borneActuelle = borneActuelle;
    }

    /**
     * Change la borne de destination.
     *
     * @param borneDest nouvelle destination
     */
    public void setBorneDest(Borne borneDest) {
        this.borneDest = borneDest;
    }

    /**
     * Change la carte visée.
     *
     * @param carteVisee nouvelle carte visée
     */
    public void setCarteVisee(Carte carteVisee) {
        this.carteVisee = carteVisee;
    }
}
