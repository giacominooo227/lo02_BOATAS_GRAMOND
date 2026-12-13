package mypack;

public class Joueur extends TasDeCartes{
    private int numero;
    private boolean isAI;
    private int nbTactiquesJouees;

    public Joueur(int numero, boolean isAI) {
        this.numero = numero;
        this.isAI = isAI;
        this.nbTactiquesJouees = 0;
    }

    public Carte getCarte(int id) {
        return cartes.get(id);
    }
}
