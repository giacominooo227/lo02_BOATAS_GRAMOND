package mypack;

public class CommandeJouerCarte implements Commande {
	private Joueur joueur;
    private int indexCarte;
    private Cible cible;

    public CommandeJouerCarte(Joueur joueur, int indexCarte, Cible cible) {
        this.joueur = joueur;
        this.indexCarte = indexCarte;
        this.cible = cible;
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public int getIndexCarte() {
        return indexCarte;
    }

    public Cible getCible() {
        return cible;
    }

    public Boolean estValide() {
        // Implémentez la logique pour vérifier si la commande est valide
        return true; // Placeholder
    }

    public void executer() {
        // Implémentez la logique pour exécuter la commande
    }
}
