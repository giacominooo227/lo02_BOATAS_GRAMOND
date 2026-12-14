package mypack;

public class TroupeElite extends CarteClan {
    private TypeTroupe type;
    private Boolean resolue;

    public TroupeElite (int id, Couleur couleur, int valeur, TypeTroupe type) {
        super(id, couleur, valeur);
        this.type = type;
        this.resolue = false;
    }

    public TypeTroupe getType() {
        return type;
    }

    public Boolean estJouable(Commande cmd) {
        return this.type.estJouable(cmd);
    }

    public Cible instructionsSupplementaires(Vue vue,Partie partie,Joueur joueur) {
        return this.type.instructionsSupplementaires(vue, partie, joueur,this);
    }

    public void setCouleur(Couleur toSet) {
        this.couleur = toSet;
    }

    public void setValeur(int toSet) {
        this.valeur = toSet;
    }

    public void executer(Commande cmd,Partie partie) {
        cmd.getCible().getBorneDest().addCarte(cmd.getJoueur().getNumero(),cmd.getCarte());
        cmd.getJoueur().removeFromDeck(cmd.getCarte());
    }

    public int revendiquer(Borne borne) {
        return 0;
    }
}
