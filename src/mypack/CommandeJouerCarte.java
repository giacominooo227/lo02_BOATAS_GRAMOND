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

    public Carte getCarte() {
        return carteAJouer;
    }

    public Cible getCible() {
        return cible;
    }

    public Boolean estValide(Partie partie) {
        boolean result = false;
        switch (partie.getModeDeJeu()) {
            case 1:
                if (!cible.getBorneDest().isFull(joueur.getNumero())) {
                    result = true;
                }
            case 2:
                if (Math.abs(partie.getJoueurByInt(1).getNbTactiquesJouees() - partie.getJoueurByInt(2).getNbTactiquesJouees()) <= 1 && this.carteAJouer.estJouable(this)) {
                    result = true;
            }
            break;
            
        }
        return result;
    }

    public void executer(Vue vue,Partie partie) {
        this.carteAJouer.executer(vue,this,partie);
        // Implémentez la logique pour exécuter la commande
    }
}
