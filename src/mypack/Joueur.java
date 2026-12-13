package mypack;

public class Joueur extends TasDeCartes{
    private int numero;
    private boolean isAI;
    private int nbTactiquesJouees;
    private boolean playedJoker;

    public Joueur(int numero, boolean isAI) {
        this.numero = numero;
        this.isAI = isAI;
        this.nbTactiquesJouees = 0;
        this.playedJoker = false;
    }

    public Carte getCarte(int id) {
        return this.cartes.get(id);
    }

    public int getNbTactiquesJouees() {
        return this.nbTactiquesJouees;
    }

    public boolean getIsAI() {
        return this.isAI;
    }

    public int getNumero() {
        return this.numero;
    }

    public boolean playedJoker() {
        return this.playedJoker;
    }
}
