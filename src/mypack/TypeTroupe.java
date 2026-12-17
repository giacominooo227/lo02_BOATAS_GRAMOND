package mypack;

import java.util.ArrayList;
import java.util.List;

/**
 * Les trois sortes de troupes d'élite, avec leurs valeurs autorisées.
 */
public enum TypeTroupe {
    JOKER(1, 9), PORTE_BOUCLIER(1, 3), ESPION(7, 7);

    private final int maxValue;
    private final int minValue;

    /**
     * @param min plus petite valeur autorisée
     * @param max plus grande valeur autorisée
     */
    TypeTroupe(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
    }

    /**
     * @return le texte décrivant les choix possibles avant la pose
     */
    public String getDescription() {
        String valeurs = minValue == maxValue ? String.valueOf(minValue) : minValue + " à " + maxValue;
        return "couleur au choix, valeur " + valeurs;
    }

    /**
     * @return la plus grande valeur autorisée
     */
    public int getMaxValue() {
        return maxValue;
    }

    /**
     * @return la plus petite valeur autorisée
     */
    public int getMinValue() {
        return minValue;
    }

    /**
     * @param cmd commande à vérifier
     * @return true si la borne est disponible et la limite du Joker respectée
     */
    public boolean estJouable(Commande cmd) {
        Borne destination = cmd.getBorneDest();
        return destination != null
                && destination.estOuverte(cmd.getNumeroJoueur())
                && respecteLimiteJoker(cmd.getJoueur());
    }

    /**
     * Liste les bornes où la troupe peut être posée. Un second Joker n'a aucune
     * cible.
     *
     * @param partie partie en cours
     * @param joueur joueur qui jouerait la troupe
     * @return une cible par borne disponible, ou une liste vide
     */
    public List<Cible> genererCibles(Partie partie, Joueur joueur) {
        if (!respecteLimiteJoker(joueur)) {
            return new ArrayList<>();
        }
        return partie.genererCiblesBornes(borne -> borne.estOuverte(joueur.getNumero()));
    }

    /**
     * Demande la borne, la couleur et, sauf pour l'Espion, la valeur.
     *
     * @param vue    interface de saisie
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @param moi    carte à configurer
     * @return une cible ne contenant que la destination
     */
    public Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur, TroupeElite moi) {
        Borne destination = partie.demanderBorneOuverte(vue, joueur);
        moi.setCouleur(vue.demanderCouleur(moi));
        if (this != ESPION) {
            moi.setValeur(vue.demanderValeur(moi));
        }
        return new Cible(null, destination, null);
    }

    /**
     * Couleur par défaut d'un type. Non utilisée actuellement : la couleur est
     * choisie par le joueur.
     *
     * @return la couleur par défaut
     */
    public Couleur resoudreCouleur() {
        switch (this) {
            case JOKER:
                return Couleur.NEUTRE;
            case PORTE_BOUCLIER:
                return Couleur.ROUGE;
            case ESPION:
                return Couleur.BLEU;
            default:
                throw new IllegalStateException("Type de troupe inconnu : " + name());
        }
    }

    /**
     * Valide la valeur choisie. L'Espion vaut toujours 7.
     *
     * @param valeurChoisie valeur demandée
     * @return la valeur à appliquer
     * @throws IllegalArgumentException si la valeur est hors limites
     */
    public int resoudreValeur(int valeurChoisie) {
        if (this == ESPION) {
            return minValue;
        }
        if (valeurChoisie < minValue || valeurChoisie > maxValue) {
            throw new IllegalArgumentException(
                    this + " accepte une valeur entre " + minValue + " et " + maxValue);
        }
        return valeurChoisie;
    }

    /**
     * @param joueur joueur concerné
     * @return false seulement pour un second Joker
     */
    private boolean respecteLimiteJoker(Joueur joueur) {
        return this != JOKER || !joueur.playedJoker();
    }

    /**
     * @return le nom affiché du type
     */
    @Override
    public String toString() {
        switch (this) {
            case JOKER:
                return "Joker";
            case PORTE_BOUCLIER:
                return "Porte-bouclier";
            case ESPION:
                return "Espion";
            default:
                return name();
        }
    }
}
