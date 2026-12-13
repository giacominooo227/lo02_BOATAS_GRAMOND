package mypack;

public class CarteClan extends Carte{
    protected Couleur couleur;
    protected int valeur;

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

    public void jouerCarte() {
        if (this.estJouable()) {
            // Implémentation de la logique pour jouer la carte
        } else {
            // Gérer le cas où la carte n'est pas jouable
        }
    }

    public Boolean estTactique() {
        return false; // Les cartes de clan ne sont pas tactiques
    }

    public Boolean estJouable() {
        // Implémentation de la logique pour déterminer si la carte est jouable
        return true; // Exemple : toutes les cartes de clan sont jouables
    }
}
