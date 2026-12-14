package mypack;

/**
 * Fabrique des 54 cartes Clan : 6 couleurs de 9 valeurs.
 */
public class FabriqueCartesStandard implements FabriqueCartes {

    /**
     * Rien à initialiser.
     */
    public FabriqueCartesStandard() {
    }

    /**
     * Les ids 1 à 9 sont les rouges, 10 à 18 les oranges, etc.
     * On retire 1 à l'id avant de diviser pour que les valeurs aillent de 1 à 9.
     *
     * @param id identifiant de 1 à 54
     * @return la carte Clan
     * @throws IllegalArgumentException si l'id est hors limites
     */
    @Override
    public Carte creerCarte(int id) {
        if (id < 1 || id > 54) {
            throw new IllegalArgumentException("Aucune carte Clan avec l'id " + id);
        }
        Couleur couleur = Couleur.values()[(id - 1) / 9];
        int valeur = (id - 1) % 9 + 1;
        return new CarteClan(id, couleur, valeur);
    }
}
