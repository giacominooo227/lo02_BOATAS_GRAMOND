package mypack;

/**
 * Fabrique des 64 cartes du mode Tactique.
 */
public class FabriqueCartesTactique implements FabriqueCartes {

    private final FabriqueCartes fabriqueClan;

    /**
     * Prépare la fabrique des cartes Clan, réutilisée pour les ids 1 à 54.
     */
    public FabriqueCartesTactique() {
        this.fabriqueClan = new FabriqueCartesStandard();
    }

    /**
     * 1 à 54 : Clan ; 55 à 58 : troupes d'élite ; 59 et 60 : modes de combat ;
     * 61 à 64 : ruses.
     *
     * @param id identifiant de 1 à 64
     * @return la carte
     * @throws IllegalArgumentException si l'id est hors limites
     */
    @Override
    public Carte creerCarte(int id) {
        if (id >= 1 && id <= 54) {
            return fabriqueClan.creerCarte(id);
        }
        switch (id) {
            case 55:
            case 56:
                return new TroupeElite(id, Couleur.NEUTRE, 0, TypeTroupe.JOKER);
            case 57:
                return new TroupeElite(id, Couleur.NEUTRE, 7, TypeTroupe.ESPION);
            case 58:
                return new TroupeElite(id, Couleur.NEUTRE, 0, TypeTroupe.PORTE_BOUCLIER);
            case 59:
                return new CarteCDB(id, RegleSpeciale.COLIN_MAILLARD);
            case 60:
                return new CarteCDB(id, RegleSpeciale.COMBAT_DE_BOUE);
            case 61:
                return new CarteTactique(id, EffetTactique.CHASSEUR_DE_PRIMES);
            case 62:
                return new CarteTactique(id, EffetTactique.STRATEGE);
            case 63:
                return new CarteTactique(id, EffetTactique.BANSHEE);
            case 64:
                return new CarteTactique(id, EffetTactique.TRAITRE);
            case 65:
                return new CarteCDB(id, RegleSpeciale.SORT_DE_DALTONISME);
            case 66:
                return new CarteTactique(id, EffetTactique.SHAMAN);
            default:
                throw new IllegalArgumentException("Aucune carte avec l'id " + id);
        }
    }
}


