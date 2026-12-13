package mypack;

public class CommandeJouerCarte implements Commande {
	private Joueur joueur;
    private Carte carteAJouer;
    private Cible cible;

    public CommandeJouerCarte(Joueur joueur, Carte carteAJouer, Cible cible) {
        this.joueur = joueur;
        this.carteAJouer = carteAJouer;
        this.cible = cible;
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public Carte getCarteAJouer() {
        return carteAJouer;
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
