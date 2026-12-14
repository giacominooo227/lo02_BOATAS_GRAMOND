package mypack;

public class CarteTactique extends Carte {
    private EffetTactique effet;

    public CarteTactique(int id, EffetTactique effet) {
        super(id);
        this.effet = effet;
    }

    public String toString() {
        return "CarteTactique [id=" + id + ", nom=" + effet.toString() + ", effet=" + effet.getEffetToString() + "]";
    }

    public EffetTactique getEffet() {
        return effet;
    }

    public Boolean estJouable(Commande cmd) {
        return this.effet.estJouable(cmd);
    }

    public Boolean estTactique() {
        return true;
    }

    public Cible instructionsSupplementaires(Vue vue,Partie partie,Joueur joueur) {
        return this.effet.instructionsSupplementaires(vue,partie,joueur);
    }

    public void executer(Vue vue,Commande cmd,Partie partie) {
        this.effet.executer(vue,cmd,partie);
        cmd.getJoueur().removeFromDeck(cmd.getCarte());
    }

    public Couleur getCouleur() {
        return null;
    }

    public int getValeur() {
        return 0;
    }

    public int revendiquer(Borne borne) {
        return 0;
    }
}