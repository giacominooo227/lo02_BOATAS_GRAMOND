package mypack;

import java.util.List;

/**
 * Les deux modes de combat.
 */
public enum RegleSpeciale {
    COLIN_MAILLARD, COMBAT_DE_BOUE;

    /**
     * @return le nombre de cartes par côté imposé par la règle
     */
    public int getCapacite() {
        return this == COMBAT_DE_BOUE ? Borne.CAPACITE_BOUE : Borne.CAPACITE_STANDARD;
    }

    /**
     * @return l'explication de la règle
     */
    public String getRegleToString() {
        switch (this) {
            case COLIN_MAILLARD:
                return "Le gagnant de la borne est celui avec la somme la plus élevée";
            case COMBAT_DE_BOUE:
                return "La borne peut accueillir 4 cartes par côté au lieu de 3";
            default:
                throw new IllegalStateException("Règle inconnue : " + name());
        }
    }

    /**
     * @param cmd commande à vérifier
     * @return true si la borne visée existe et n'est pas revendiquée
     */
    public boolean estJouable(Commande cmd) {
        Borne destination = cmd.getBorneDest();
        return destination != null && !destination.isOwned();
    }

    /**
     * Liste les bornes sur lesquelles le mode de combat peut être posé : toutes
     * celles qui ne sont pas revendiquées.
     *
     * @param partie partie en cours
     * @return une cible par borne libre
     */
    public List<Cible> genererCibles(Partie partie) {
        return partie.genererCiblesBornes(borne -> !borne.isOwned());
    }

    /**
     * Demande la borne sur laquelle poser le mode de combat.
     *
     * @param vue    interface de saisie
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @return une cible ne contenant que la destination
     */
    public Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur) {
        Borne destination = partie.demanderBorne(vue,
                "Numéro de la borne où poser le mode de combat (1 à 9)",
                borne -> !borne.isOwned(),
                "Cette borne est déjà revendiquée.");
        return new Cible(null, destination, null);
    }

    /**
     * Départage une borne. Colin-Maillard : somme des 3 meilleures valeurs.
     * Combat de boue : meilleur groupe de 3 cartes parmi 4.
     *
     * @param borne borne complète
     * @return 1 ou 2
     */
    public int revendiquer(Borne borne) {
        switch (this) {
            case COLIN_MAILLARD:
                return borne.designerVainqueur(borne.sommeMeilleuresCartes(1), borne.sommeMeilleuresCartes(2));
            case COMBAT_DE_BOUE:
                return borne.designerVainqueur(borne.scoreMeilleurTriplet(1), borne.scoreMeilleurTriplet(2));
            default:
                throw new IllegalStateException("Règle inconnue : " + name());
        }
    }

    /**
     * @return le nom affiché de la règle
     */
    @Override
    public String toString() {
        switch (this) {
            case COLIN_MAILLARD:
                return "Colin-Maillard";
            case COMBAT_DE_BOUE:
                return "Combat de boue";
            default:
                return name();
        }
    }
}
