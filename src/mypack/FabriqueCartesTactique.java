package mypack;

public class FabriqueCartesTactique implements FabriqueCartes {

    public FabriqueCartesTactique() {
        // Constructor implementation
    }

    public Carte creerCarte(int id) {
        Carte card = null;

        if (id >= 1 && id <= 54) {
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
            card = new CarteClan(id, c, id % 9);
        }
        else if (id >= 55 && id <= 64) {
            if (id == 55 || id == 56) {
                card = new TroupeElite(id, Couleur.NEUTRE, 0, TypeTroupe.JOKER);
            }
            else if (id == 57) {
                card = new TroupeElite(id, Couleur.NEUTRE, 7, TypeTroupe.ESPION);
            }
            else if (id == 58) {
                card = new TroupeElite(id, Couleur.NEUTRE, 0, TypeTroupe.PORTE_BOUCLIER);
            }
            else if (id == 59) {
                card = new CarteCDB(id, RegleSpeciale.COLIN_MAILLARD);
            }
            else if (id == 60) {
                card = new CarteCDB(id, RegleSpeciale.COMBAT_DE_BOUE);
            }
            else if (id == 61) {
                card = new CarteTactique(id, EffetTactique.CHASSEUR_DE_PRIMES);
            }
            else if (id == 62) {
                card = new CarteTactique(id, EffetTactique.STRATEGE);
            }
            else if (id == 63) {
                card = new CarteTactique(id, EffetTactique.BANSHEE);
            }
            else {
                card = new CarteTactique(id, EffetTactique.TRAITRE); // id == 64
            }
        }
        else {
            throw new IllegalArgumentException("");
        }

        return card;
    }
}
