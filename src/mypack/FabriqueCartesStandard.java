package mypack;

public class FabriqueCartesStandard implements FabriqueCartes {

    public FabriqueCartesStandard() {
        // Constructor implementation
    }

    public Carte creerCarte(int id) {
        Couleur c = null;
        if (id >= 1 && id <= 9) {
            c = Couleur.ROUGE;
        }
        else if (id >= 10 && id <= 18) {
            c = Couleur.ORANGE;
        }
        else if (id >= 19 && id <= 27) {
            c = Couleur.ORANGE;
        }
        else if (id >= 28 && id <= 36) {
            c = Couleur.ORANGE;
        }
        else if (id >= 37 && id <= 45) {
            c = Couleur.ORANGE;
        }
        else if (id >= 46 && id <= 54) {
            c = Couleur.VIOLET;
        }
        else {
            throw new IllegalArgumentException("");
        }
        // Implementation for creating standard cards
        return new CarteClan(id,c,id%9);
    }
}
