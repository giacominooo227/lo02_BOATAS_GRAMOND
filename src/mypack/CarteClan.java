package mypack;

import java.util.Comparator;

public class CarteClan extends Carte{
    protected Couleur couleur;
    protected int valeur;
    public static final Comparator<CarteClan> PAR_VALEUR = Comparator.comparingInt(c -> c.valeur);

    public CarteClan(int id, Couleur couleur, int valeur) {
        super(id);
        this.couleur = couleur;
        this.valeur = valeur;
    }

    public String toString() {
        return "CarteClan [id=" + id + ", couleur=" + couleur + ", valeur=" + valeur + "]";
    }

    //Aucune valeur ne doit être modifiée après la création de la carte, donc pas de setters pour couleur et valeurs
    public Couleur getCouleur() {
        return couleur;
    }

    public int getValeur() {
        return valeur;
    }

    public Boolean estTactique() {
        return false; // Les cartes de clan ne sont pas tactiques
    }

    public Boolean estJouable(Commande cmd) {
        // Implémentation de la logique pour déterminer si la carte est jouable
        return true; // Exemple : toutes les cartes de clan sont jouables
    }

    public Cible instructionsSupplementaires(Vue vue,Partie partie,Joueur joueur) {
        int cible = 0;
        while (true) { 
            cible = vue.askForInt("Entrez le numéro de la borne où jouer la carte (1 à 9) : ");
            if (cible < 1 || cible > 9) {
                vue.say("Le numéro doit être compris entre 1 et 9.");
                continue;
            }
            if (vue.askForBoolean("Vous avez choisi la borne n°" + cible + ". Confirmez-vous ? (o/n) : ")) {
                break;
            }
        }
        return new Cible(null,partie.getBorneByID(cible),null);
    }

    public void executer(Vue vue,Commande cmd,Partie partie) {
        cmd.getCible().getBorneDest().addCarte(cmd.getJoueur().getNumero(),cmd.getCarte());
        cmd.getJoueur().removeFromDeck(cmd.getCarte());
    }

    public int revendiquer(Borne borne) {
        return 0;
    }
}
