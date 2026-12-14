package mypack;

public class CarteCDB extends Carte {
    private RegleSpeciale regleSpeciale;

    public CarteCDB(int id, RegleSpeciale regleSpeciale) {
        super(id);
        this.regleSpeciale = regleSpeciale;
    }

    public String toString() {
        return "CarteCDB [id=" + id + ", nom=" + regleSpeciale.toString() + ", effet=" + regleSpeciale.getRegleToString() + "]";
    }

    public RegleSpeciale getRegleSpeciale() {
        return regleSpeciale;
    }

    public RegleSpeciale getEffet() {
        return regleSpeciale;
    }

    public Boolean estJouable(Commande cmd) {
        return this.regleSpeciale.estJouable(cmd);
    }

    public Boolean estTactique() {
        return true;
    }

    public void jouerCarte() {
        // Implémentation de l'effet de la carte tactique
    }

    public Cible instructionsSupplementaires(Vue vue,Partie partie,Joueur joueur) {
        return this.regleSpeciale.instructionsSupplementaires(vue, partie, joueur);
    }

    public void executer(Vue vue,Commande cmd,Partie partie) {
        partie.getDefausse().ajouterCarteHaut(cmd.getCible().getBorneDest().getRegleSpeciale());
        cmd.getCible().getBorneDest().setRegleSpeciale(cmd.getCarte());
        cmd.getJoueur().removeFromDeck(cmd.getCarte());
    }

    public Couleur getCouleur() {
        return null;
    }

    public int getValeur() {
        return 0;
    }

    public int revendiquer(Borne borne) {
        return this.regleSpeciale.revendiquer(borne);
    }
}